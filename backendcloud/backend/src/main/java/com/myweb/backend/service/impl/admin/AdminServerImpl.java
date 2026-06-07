package com.myweb.backend.service.impl.admin;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.myweb.backend.mapper.*;
import com.myweb.backend.pojo.*;
import com.myweb.backend.service.admin.AdminService;
import com.myweb.backend.service.impl.utils.UserDetailsImpl;
import com.myweb.backend.service.user.UserAddRatingService;
import com.myweb.backend.utils.Oss;
import com.myweb.backend.utils.form.SkillForm;
import com.myweb.backend.utils.form.SkinForm;
import com.myweb.backend.utils.form.UpdateUserForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AdminServerImpl implements AdminService {

    private static final Set<String> ALLOWED_PROTOCOLS = new HashSet<>(Arrays.asList("https", "http"));

    private static final Set<String> ALLOWED_HOSTS = new HashSet<>(Arrays.asList(
        "workimages-ly.oss-cn-nanjing.aliyuncs.com",
        "oss-cn-nanjing.aliyuncs.com"
    ));

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WebMessageMapper webMessageMapper;
    @Autowired
    private UserAddRatingService userAddRatingService;
    
    @Autowired
    private SkinMapper skinMapper;
    @Autowired
    private SkillMapper skillMapper;
    @Autowired
    private UserSkinMapper userSkinMapper;
    @Autowired
    private UserSkillMapper userSkillMapper;
    private Map<String, String> map;
    
    @Override
    public JSONObject getAllUserInfo(Integer page) {
        IPage<User> userIPage = new Page<>(page, 10);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("id");
        
        List<User> userList = userMapper.selectPage(userIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();
        
        for (User user : userList) {
            JSONObject ans = new JSONObject();
            ans.put("userId", user.getId());
            ans.put("userName", user.getUsername());
            ans.put("userRating", user.getRating());
            ans.put("userStatus", user.getStatus());
            ans.put("userMoney", user.getMoney());
            ans.put("userViolationNum", user.getViolationNum());
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("userInfos", list);
        resp.put("record_count", userMapper.selectCount(null));
        return resp;
    }

    @Override
    public Map<String, String> updateUserStatus(Integer userId, Integer status) {
        User user = userMapper.selectById(userId);
        map = new HashMap<>();
        user.setStatus(status);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> updateBackground(MultipartFile file) {
        map = new HashMap<>();
        String photo_url = null;
        try {
            photo_url = Oss.getFileUrl(file);
        } catch (IOException e) {
            map.put("success_message", "修改失败！照片过大！");
            throw new RuntimeException(e);
        }
        WebMessage webMessage = webMessageMapper.selectOne(null);
        webMessage.setBackground(photo_url);
        webMessageMapper.updateById(webMessage);
        map.put("success_message", "success");
        map.put("background_url", photo_url);
        return map;
    }

    @Override
    public Map<String, String> updateWebTitle(String title) {
        map = new HashMap<>();
        if ("".equals(title) || title.length() == 0) {
            map.put("success_message", "网站名字不能为空！！！");
            return map;
        }
        if (title.length() >= 13) {
            map.put("success_message", "网站名字过长！！！");
        }
        
        map.put("success_message", "success");
        map.put("title", title);
        WebMessage webMessage = webMessageMapper.selectOne(null);
        webMessage.setTitle(title);
        webMessageMapper.updateById(webMessage);
        return map;
    }

    @Override
    public Map<String, String> updateUserTankSkin(Integer userId) {
 
        return null;
    }

    @Override
    public Map<String, String> updateUserRating(Integer userId, Integer score) {
        userAddRatingService.addRating(userId, score);
        return null;
    }

    @Override
    public Map<String, String> updateUserMoney(Integer userId) {
        return null;
    }

    @Override
    public Map<String, String> updateUserMessage(UpdateUserForm updateUserForm) {
        map = new HashMap<>();
        
        if (updateUserForm.getRating() > 2500 || updateUserForm.getUserId() < 0) {
            map.put("success_message", "天梯分不合适！！！");
            return map;
        }
        
        if (updateUserForm.getMoney() > 1000 || updateUserForm.getMoney() < 0) {
            map.put("success_message", "积分不合适！！！");
            return map;
        }
        
        User user = userMapper.selectById(updateUserForm.getUserId());
        user.setRating(updateUserForm.getRating());
        user.setMoney(updateUserForm.getMoney());
        user.setViolationNum(updateUserForm.getViolationNum());
        
        if (user.getViolationNum() > 3) {
            user.setStatus(-1);
        }
        if (user.getViolationNum() <= 3 && user.getStatus() != 0) {
            user.setStatus(1);
        }
        userMapper.updateById(user);
        map.put("success_message", "success");
        return map;
    }

    private boolean validateImageUrl(String urlString) {
        if (urlString == null || urlString.trim().isEmpty()) {
            return false;
        }
        try {
            URL url = URI.create(urlString).toURL();
            String protocol = url.getProtocol().toLowerCase();
            if (!ALLOWED_PROTOCOLS.contains(protocol)) {
                return false;
            }
            String host = url.getHost().toLowerCase();
            return ALLOWED_HOSTS.contains(host);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Map<String, String> createSkin(SkinForm sKinForm) {
        map = new HashMap<>();
        if ("".equals(sKinForm.getSkinImg()) || 
                sKinForm.getExtraDamage() < 0 || 
                sKinForm.getExtraDamage() == null ||
                sKinForm.getExtraHp() < 0 ||
                sKinForm.getExtraHp() == null ||
                sKinForm.getCooling() < 0.0 || 
                sKinForm.getCooling() > 1.0 ||
                sKinForm.getPrice() == null ||
                "".equals(sKinForm.getRole())
        ) {
            map.put("success_message", "参数有误!!!");
            return map;
        }

        if (!validateImageUrl(sKinForm.getSkinImg())) {
            map.put("success_message", "图片URL不合法，仅允许阿里云OSS域名");
            return map;
        }
        
        Skin skin = new Skin(null, sKinForm.getSkinName(),sKinForm.getSkinImg(), sKinForm.getExtraDamage(), sKinForm.getExtraHp(), sKinForm.getCooling(), sKinForm.getPrice(),sKinForm.getRole());
        skinMapper.insert(skin);
        map = new HashMap<>();
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> createSkill(SkillForm skillForm) {
        map = new HashMap<>();
        
        if ("".equals(skillForm.getSkillImg()) ||
                skillForm.getDamage() < 0 ||
                skillForm.getDamage() == null ||
                skillForm.getCoolingTime() < 0 ||
                skillForm.getCoolingTime() == null ||
                skillForm.getExtraSpeed() < -10 ||
                skillForm.getExtraSpeed() > 10 ||
                skillForm.getPrice() < 0 ||
                skillForm.getPrice() == null ||
                skillForm.getNeedRating() < 0 ||
                skillForm.getNeedRating() == null
        ){
            map.put("success_message", "参数有误!!!");
            return map;
        }

        if (!validateImageUrl(skillForm.getSkillImg())) {
            map.put("success_message", "图片URL不合法，仅允许阿里云OSS域名");
            return map;
        }
        
        Skill skill = new Skill(null, skillForm.getSkillName(),skillForm.getSkillImg(), 
                skillForm.getDamage(), skillForm.getCoolingTime(), skillForm.getExtraSpeed(), 
                skillForm.getPrice(), skillForm.getNeedRating());
        System.out.println(skill);
        skillMapper.insert(skill);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> updateSkin(Skin skin) {
        map = new HashMap<>();
        if (    skin.getId() == null ||
                "".equals(skin.getSkinImg()) ||
                skin.getExtraDamage() == 0 ||
                skin.getExtraDamage() == null ||
                skin.getExtraHp() == 0 ||
                skin.getExtraHp() == null ||
                skin.getCooling() <= 0.0 ||
                skin.getCooling() > 1.0 ||
                skin.getPrice() == null ||
                "".equals(skin.getRole())
        ) {
            map.put("success_message", "参数有误!!!");
            return map;
        }

        if (skin.getSkinImg() != null && !skin.getSkinImg().isEmpty()) {
            if (!validateImageUrl(skin.getSkinImg())) {
                map.put("success_message", "图片URL不合法，仅允许阿里云OSS域名");
                return map;
            }
        }

        Skin skin1 = skinMapper.selectById(skin.getId());
        skin1.setSkinName(skin.getSkinName());
        if(skin.getSkinImg() != null && !skin.getSkinImg().equals("")) {
            skin1.setSkinImg(skin.getSkinImg());
        }
        skin1.setCooling(skin.getCooling());
        skin1.setExtraHp(skin.getExtraHp());
        skin1.setRole(skin.getRole());
        skin1.setPrice(skin.getPrice());
        skin1.setExtraDamage(skin.getExtraDamage());
        
        skinMapper.updateById(skin1);
        map = new HashMap<>();
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> updateSkill(Skill skill) {
        map = new HashMap<>();

        if ("".equals(skill.getSkillImg()) ||
                skill.getDamage() < 0 ||
                skill.getDamage() == null ||
                skill.getCoolingTime() < 0 ||
                skill.getCoolingTime() == null ||
                skill.getExtraSpeed() < -10 ||
                skill.getExtraSpeed() > 10 ||
                skill.getPrice() < 0 ||
                skill.getPrice() == null ||
                skill.getNeedRating() < 0 ||
                skill.getNeedRating() == null
        ){
            map.put("success_message", "参数有误!!!");
            return map;
        }

        if (skill.getSkillImg() != null && !skill.getSkillImg().isEmpty()) {
            if (!validateImageUrl(skill.getSkillImg())) {
                map.put("success_message", "图片URL不合法，仅允许阿里云OSS域名");
                return map;
            }
        }

        Skill skill1 = skillMapper.selectById(skill.getId());
        if (skill.getSkillImg() != null && !"".equals(skill.getSkillImg())) {
            skill1.setSkillImg(skill.getSkillImg());
        }
        skill1.setDamage(skill.getDamage());
        skill1.setCoolingTime(skill.getCoolingTime());
        skill1.setExtraSpeed(skill.getExtraSpeed());
        skill1.setPrice(skill.getPrice());
        skill1.setNeedRating(skill.getNeedRating());
        skillMapper.updateById(skill1);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public JSONObject getAllSkinInfo(Integer page) {
        IPage<Skin> skinIPage = new Page<>(page, 10);
        QueryWrapper<Skin> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("id");

        List<Skin> skinList = skinMapper.selectPage(skinIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();

        for (Skin skin : skinList) {
            JSONObject ans = new JSONObject();
            ans.put("skinId", skin.getId());
            ans.put("skinName", skin.getSkinName());
            ans.put("skinImg", skin.getSkinImg());
            ans.put("extraDamage", skin.getExtraDamage());
            ans.put("extraHp", skin.getExtraHp());
            ans.put("cooling", skin.getCooling());
            ans.put("price", skin.getPrice());
            ans.put("role", skin.getRole());
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("skinInfos", list);
        resp.put("record_count", skinMapper.selectCount(null));
        return resp;
    }

    @Override
    public JSONObject getAllSkillInfo(Integer page) {
        IPage<Skill> skillIPage = new Page<>(page, 10);
        QueryWrapper<Skill> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("id");

        List<Skill> skillList = skillMapper.selectPage(skillIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();

        for (Skill skill : skillList) {
            JSONObject ans = new JSONObject();
            ans.put("skillId", skill.getId());
            ans.put("skillName", skill.getSkillName());
            ans.put("skillImg", skill.getSkillImg());
            ans.put("skillDamage", skill.getDamage());
            ans.put("skillCoolingTime", skill.getCoolingTime());
            ans.put("skillExtraSpeed", skill.getExtraSpeed());
            ans.put("skillPrice", skill.getPrice());
            ans.put("skillNeedRating", skill.getNeedRating());
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("SkillInfos", list);
        resp.put("record_count", skillMapper.selectCount(null));
        return resp;
    }

    @Override
    public Map<String, String> uploadImg(MultipartFile file) {
        Map<String, String> map = new HashMap<>();
        String photo_url = null;
        try {
            photo_url = Oss.getFileUrl(file);
        } catch (IOException e) {
            map.put("success_message", "修改失败！照片过大！");
            throw new RuntimeException(e);
        }
        
        map.put("success_message", "success");
        map.put("photo_url", photo_url);
        return map;
    }

    @Override
    public Map<String, String> deleteSkin(Integer skinId) {
        map = new HashMap<>();
        skinMapper.deleteById(skinId);
        QueryWrapper<UserSkin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("skin_id", skinId);
        userSkinMapper.delete(queryWrapper);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> deleteSkill(Integer skillId) {
        map = new HashMap<>();
        skillMapper.deleteById(skillId);
        QueryWrapper<UserSkill> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("skill_id", skillId);
        userSkillMapper.delete(queryWrapper);
        map.put("success_message", "success");
        return map;
    }


}
