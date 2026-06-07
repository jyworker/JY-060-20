package com.myweb.backend.consumer.utils;

import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.consumer.WebSocketServer;
import com.myweb.backend.pojo.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.locks.ReentrantLock;


public class GamePool extends Thread{
    private ReentrantLock lock = new ReentrantLock();
    private List<Players> gamePlayers = new ArrayList<>();

    private String status = "playing"; // playing , finishing

    public void setStatus(String status) {
        this.status = status;
    }

    public void addPlayers(Players players) {
        lock.lock();
        try {
            gamePlayers.add(players);
        } finally {
            lock.unlock();
        }
    }

    public void removePlayers(User user) {
        lock.lock();
        try {
            List<Players> playersList = new ArrayList<>();
            for (Players players : gamePlayers) {
                if (players.getA().equals(user) || players.getB().equals(user)) {
                    continue;
                }
                playersList.add(players);
            }
            gamePlayers = playersList;
        } finally {
            lock.unlock();
        }
    }

    private void get_random_number() {
        Random random = new Random();
        for (Players players : gamePlayers) {
            User a = players.getA();
            User b = players.getB();
            for (int i = 0; i < 3; i ++ ) {
                Integer number = random.nextInt(4);
                send_A_B(number, a, b, i);
            }
        }
    }
    
    private void send_A_B(Integer num, User A, User B, Integer cnt) {
        JSONObject resp = new JSONObject();
        resp.put("event", "set_bot_direction");
        resp.put("set_where", cnt);
        resp.put("direction", num);
        WebSocketServer.users.get(A.getId()).sendMessage(resp.toJSONString());
        WebSocketServer.users.get(B.getId()).sendMessage(resp.toJSONString());
    }
    private void random_event_props() {
        Random random = new Random();
        JSONObject ans = new JSONObject();
        int count = random.nextInt(2) + 2;
        List<JSONObject> list = new ArrayList<>();
        for (int i = 0; i < count; i ++) {
            JSONObject resp = new JSONObject();
            switch (i) {
                case 0:
                    resp.put("props", "KillAll");
                    break;
                case 1:
                    resp.put("props", "RestoreHp");
                    break;
                case 2:
                    resp.put("props", "AddTime");
                    break;
            }
            int x = random.nextInt(9) + 2;
            int y = random.nextInt(20) + 2;
            resp.put("r", x);
            resp.put("c", y);
            list.add(resp);
        }
        ans.put("event", "random_props");
        ans.put("props", list);
        sends_event(ans);
    }
    private void sends_event(JSONObject resp) {
        for (Players players : gamePlayers) {
            User a = players.getA();
            User b = players.getB();
            WebSocketServer.users.get(a.getId()).sendMessage(resp.toJSONString());
            WebSocketServer.users.get(b.getId()).sendMessage(resp.toJSONString());
        }
    }
    
   
    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(1500);
                lock.lock();
                try {
                    random_event_props();
                } finally {
                    lock.unlock();
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
