package com.myweb.backend.service.impl.user.account;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.gson.JsonObject;
import com.myweb.backend.mapper.*;
import com.myweb.backend.pojo.*;
import com.myweb.backend.service.impl.utils.UserDetailsImpl;
import com.myweb.backend.service.user.account.InfoService;
import com.myweb.backend.utils.Oss;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InfoServiceImpl implements InfoService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserSkinMapper userSkinMapper;
    @Autowired
    private SkinMapper skinMapper;

    @Override
    public Map<String, String> getinfo() {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        
        Map<String, String> map = new HashMap<>();

        map.put("success_message", "success");
        map.put("id", user.getId().toString());
        map.put("username", user.getUsername());
        map.put("photo", user.getPhoto());
        map.put("rating", String.valueOf(user.getRating()));
        map.put("money", String.valueOf(user.getMoney()));
        map.put("user_status", String.valueOf(user.getStatus()));
        map.put("usingSkinId", String.valueOf(user.getUsingSkinId()));
        
        return map;
    }

    @Override
    public Map<String, String> updateImg(MultipartFile file) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        Map<String, String> map = new HashMap<>();
        String photo_url = null;
        try {
            photo_url = Oss.getFileUrl(file);
        } catch (IOException e) {
            map.put("success_message", "修改失败！照片过大！");
            throw new RuntimeException(e);
        }

        user.setPhoto(photo_url);

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", user.getId());
        userMapper.update(user, queryWrapper);
        map.put("success_message", "success");
        map.put("photo_url", photo_url);
        return map;
    }

    @Override
    public Map<String, String> updatePassword(String password, String newPassword, String twicePassword) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        Map<String, String> map = new HashMap<>();

        if (password == null) {
            map.put("success_message", "密码不能为空");
            return map;
        }

        if (newPassword == null || twicePassword == null) {
            map.put("success_message", "密码不能为空");
            return map;
        }
        if (password.length() == 0 || newPassword.length() == 0 || twicePassword.length() == 0) {
            map.put("success_message", "密码不能为空");
            return map;
        }
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            map.put("success_message", "原密码不正确");
            return map;
        }
        if (!newPassword.equals(twicePassword)) {
            map.put("success_message", "两次密码不一致");
            return map;
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            map.put("success_message", "原密码与修改密码相同");
            return map;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public JSONObject getSkinStoreInfo(Integer page) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        
        
        IPage<Skin> skinIPage = new Page<>(page, 10);
        QueryWrapper<Skin> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("id");

        List<Skin> skinList = skinMapper.selectPage(skinIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();
        
        QueryWrapper<UserSkin> skinQueryWrapper = new QueryWrapper<>();
        skinQueryWrapper.eq("user_id", user.getId());
        List<UserSkin> userSkins = userSkinMapper.selectList(skinQueryWrapper);
        List<Integer> list1 = new ArrayList<>();
        
        for (UserSkin userSkin : userSkins) {
            list1.add(userSkin.getSkinId());
        }
        for (Skin skin : skinList) {
            JSONObject ans = new JSONObject();
            if (!list1.contains(skin.getId())) continue;
            ans.put("skinId", skin.getId());
            ans.put("skinName", skin.getSkinName());
            ans.put("skinImg", skin.getSkinImg());
            ans.put("extraDamage", skin.getExtraDamage());
            ans.put("extraHp", skin.getExtraHp());
            ans.put("cooling", skin.getCooling());
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("skinInfos", list);
        resp.put("record_count", list.size());
        return resp;
    }
    
}
