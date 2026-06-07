package com.myweb.backend.consumer;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.consumer.utils.Game;
import com.myweb.backend.consumer.utils.GamePool;
import com.myweb.backend.consumer.utils.JwtAuthentication;
import com.myweb.backend.consumer.utils.Players;
import com.myweb.backend.mapper.RecordMapper;
import com.myweb.backend.mapper.SkinMapper;
import com.myweb.backend.mapper.UserMapper;
import com.myweb.backend.pojo.Skin;
import com.myweb.backend.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint("/websocket/{token}")  // 注意不要以'/'结尾
public class WebSocketServer {

    private Session session = null;//webscoket自己的线程
    private User user;
    final public static ConcurrentHashMap<Integer, WebSocketServer> users = new ConcurrentHashMap<>();//建立一个安全的对所有session开放的线程为了获取当前用户的线程

    private static UserMapper userMapper;
    @Autowired
    public void setUserMapper(UserMapper userMapper) {//由于websocket不是一个标准的spring文件，在注入数据库的时候必须要弄成一个全局的变量的单体
        WebSocketServer.userMapper = userMapper;
    }
    private static RecordMapper recordMapper;
    @Autowired
    public void setRecordMapper(RecordMapper recordMapper) {
        WebSocketServer.recordMapper = recordMapper;
    }
    private static RestTemplate restTemplate;
    @Autowired
    public void setRestTemplate(RestTemplate restTemplate) {
        WebSocketServer.restTemplate = restTemplate;
    }
    
    private static SkinMapper skinMapper;
    @Autowired
    public void setSkinMapper(SkinMapper skinMapper) {
        WebSocketServer.skinMapper = skinMapper;
    }

    private final static String addPlayerUrl = "http://127.0.0.1:4001/player/add/";
    private final static String removePlayerUrl = "http://127.0.0.1:4001/player/remove/";

    public final static GamePool gamePool = new GamePool();
    
    
    
    // -------------------------------------------------
    public static void startGame(Integer aId, Integer bId, String difficulty) {
        System.out.println("匹配成功！！");
        User a = userMapper.selectById(aId);
        User b = userMapper.selectById(bId);
        Game game = new Game(13, 25, 40, 20);
        game.create_water_wall_map();
        
        Skin userASkin = skinMapper.selectById(a.getUsingSkinId());
        Skin userBSkin = skinMapper.selectById(b.getUsingSkinId());
        
        JSONObject respA = new JSONObject();
        respA.put("event", "success_matching");
        respA.put("left_or_right", "left");
        respA.put("opponent_userid", b.getId());
        respA.put("opponent_username", b.getUsername());
        respA.put("opponent_photo", b.getPhoto());
        respA.put("water_wall_map", game.getG());
        respA.put("opskinId", b.getUsingSkinId());
        respA.put("opextraDamage", userBSkin.getExtraDamage());
        respA.put("opextraHp", userBSkin.getExtraHp());
        respA.put("opcooling", userBSkin.getCooling());
        users.get(a.getId()).sendMessage(respA.toJSONString());

        JSONObject respB = new JSONObject();
        respB.put("event", "success_matching");
        respB.put("left_or_right", "right");
        respB.put("opponent_userid", a.getId());
        respB.put("opponent_username", a.getUsername());
        respB.put("opponent_photo", a.getPhoto());
        respB.put("water_wall_map", game.getG());
        respB.put("opskinId", a.getUsingSkinId());
        respB.put("opextraDamage", userASkin.getExtraDamage());
        respB.put("opextraHp", userASkin.getExtraHp());
        respB.put("opcooling", userASkin.getCooling());
        users.get(b.getId()).sendMessage(respB.toJSONString());
        
        Players players = new Players(a, b);
        
        if (Objects.equals(difficulty, "normal")) {
            players.setEnemy_number(20);
        } else if (Objects.equals(difficulty, "hard")) {
            players.setEnemy_number(30);
        }
        
        gamePool.addPlayers(players);
    }


    @OnOpen
    public void onOpen(Session session, @PathParam("token") String token) throws IOException {
        // 建立连接
        System.out.println("Connection");
        this.session = session;
        Integer userId = JwtAuthentication.getUserId(token);
        this.user = userMapper.selectById(userId);

        if (this.user != null) {
            users.put(userId, this);
        } else {
            this.session.close();
        }
        System.out.println(users);
    }

    @OnClose
    public void onClose() {// 关闭链接
        System.out.println("disconnection");
        if (this.user != null) {
            gamePool.removePlayers(this.user);
            users.remove(this.user.getId());
            MultiValueMap<String, String> data = new LinkedMultiValueMap<>();
            data.add("user_id", this.user.getId().toString());
            restTemplate.postForEntity(removePlayerUrl, data, String.class);
        }
    }

    private void startMatching(String difficulty) {
        System.out.println("startMatching");
        MultiValueMap<String, String> data = new LinkedMultiValueMap<>();
        data.add("user_id", this.user.getId().toString());
        data.add("rating", this.user.getRating().toString());
        data.add("difficulty", difficulty);
        restTemplate.postForEntity(addPlayerUrl, data, String.class);
    }

    private void stopMatching() {
        System.out.println("stopMatching");
        MultiValueMap<String, String> data = new LinkedMultiValueMap<>();
        data.add("user_id", this.user.getId().toString());
        restTemplate.postForEntity(removePlayerUrl, data, String.class);
    }
    //-------------------------------------------------
    @OnMessage
    public void onMessage(String message, Session session) {// 从Client接收消息
        JSONObject data = JSONObject.parseObject(message);
        String event = data.getString("event");
        if ("start-matching".equals(event)) { // event可能会被恶意串改以及可能为空
            startMatching(data.getString("difficulty"));
        } else if ("stop-matching".equals(event)) {
            stopMatching();
        } else if ("set_direction".equals(event)) {
            setDirection(data);
        } else if ("set_show_fireball".equals(event)) {
            set_show_fireball(data);
        } else if ("set_x_y".equals(event)) {
            set_x_y(data);
        } else if ("set_img".equals(event)) {
            set_img(data);
        } else if ("update_bot_num".equals(event)) {
            update_bot_num(data);
        } else if ("send_to_message".equals(event)) {
            sent_to_message(data);
        } else if ("set_enemy_direction".equals(event)) {
            set_enemy_direction(data);
        }
    }

    private void update_bot_num(JSONObject data) {
        JSONObject resp = new JSONObject();
        User a = userMapper.selectById(Integer.parseInt(data.getString("opponent_userid")));
        resp.put("event", "update_bot_num");
        resp.put("num", data.getString("num"));
        //System.out.println(data.toJSONString());
        users.get(a.getId()).sendMessage(resp.toJSONString());
    }

    private void set_show_fireball(JSONObject data) {
        JSONObject resp = new JSONObject();
        User a = userMapper.selectById(Integer.parseInt(data.getString("userid")));
        User b = userMapper.selectById(Integer.parseInt(data.getString("opponent_userid")));
        resp.put("event","set_show_fireball");
        resp.put("opponent_userid", a.getId());
        resp.put("x", data.getString("x"));
        resp.put("y", data.getString("y"));
        resp.put("direction", data.getString("direction"));
        resp.put("skillImg", data.getString("skillImg"));
        resp.put("skillDamage", data.getString("skillDamage"));
        resp.put("skillExtraSpeed", data.getString("skillExtraSpeed"));
        users.get(b.getId()).sendMessage(resp.toJSONString());
    }

    private void set_img(JSONObject data) {

        JSONObject resp = new JSONObject();
        User a = userMapper.selectById(Integer.parseInt(data.getString("userid")));
        User b = userMapper.selectById(Integer.parseInt(data.getString("opponent_userid")));
        resp.put("event", "set_img");
        resp.put("opponent_userid", a.getId());
        resp.put("direction", data.getString("direction"));
        //System.out.println(data.toJSONString());
        users.get(b.getId()).sendMessage(resp.toJSONString());
    }

    private void set_x_y(JSONObject data) {
        JSONObject resp = new JSONObject();
        User a = userMapper.selectById(Integer.parseInt(data.getString("userid")));
        User b = userMapper.selectById(Integer.parseInt(data.getString("opponent_userid")));
        resp.put("event", "set_x_y");
        resp.put("opponent_userid", a.getId());
        resp.put("x", data.getString("x"));
        resp.put("y", data.getString("y"));
        //System.out.println(data.toJSONString());
        users.get(b.getId()).sendMessage(resp.toJSONString());
    }

    private void setDirection(JSONObject data) {
        JSONObject resp = new JSONObject();
        User a = userMapper.selectById(Integer.parseInt(data.getString("userid")));
        User b = userMapper.selectById(Integer.parseInt(data.getString("opponent_userid")));
        resp.put("event", "set_direction");
        resp.put("opponent_userid", a.getId());
        resp.put("direction", data.getString("direction"));
        //System.out.println(data.toJSONString());
        users.get(b.getId()).sendMessage(resp.toJSONString());
    }
    private void sent_to_message(JSONObject data) {
        JSONObject resp = new JSONObject();
        User user = userMapper.selectById(Integer.parseInt(data.getString("opponent_userid")));
        resp.put("event", "send_to_message");
        resp.put("new_message", data.getString("new_message"));
        users.get(user.getId()).sendMessage(resp.toJSONString());
    }
    
    private void set_enemy_direction(JSONObject data) {
        JSONObject resp = new JSONObject();
        User a = userMapper.selectById(Integer.parseInt(data.getString("opponent_userid")));
        resp.put("event", "set_enemy_direction");
        resp.put("enemy_r", data.getString("enemy_r"));
        resp.put("enemy_c", data.getString("enemy_c"));
        resp.put("enemy_init_where", data.getString("enemy_init_where"));
        resp.put("direction", data.getString("direction"));
        users.get(a.getId()).sendMessage(resp.toJSONString());
    } 
    
    public void sendMessage(String message) {
        synchronized (this.session) {
            try{
                this.session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
    }
}