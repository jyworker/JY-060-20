package com.myweb.backend.service.impl.store;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.myweb.backend.mapper.SkinMapper;
import com.myweb.backend.mapper.UserMapper;
import com.myweb.backend.mapper.UserSkinMapper;
import com.myweb.backend.pojo.Skin;
import com.myweb.backend.pojo.User;
import com.myweb.backend.pojo.UserSkin;
import com.myweb.backend.service.impl.utils.UserDetailsImpl;
import com.myweb.backend.service.prohibit.ProhibitService;
import com.myweb.backend.service.store.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StoreServiceImpl implements StoreService {
    @Autowired
    private SkinMapper skinMapper;
    @Autowired
    private UserSkinMapper userSkinMapper;
    @Autowired
    private UserMapper userMapper;
    private Map<String, String> map = new HashMap<>();
    @Autowired
    private ProhibitService prohibitService;
    
    @Override
    public JSONObject getSkinsStore(Integer page) {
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
            ans.put("skinId", skin.getId());
            ans.put("skinName", skin.getSkinName());
            ans.put("skinImg", skin.getSkinImg());
            ans.put("extraDamage", skin.getExtraDamage());
            ans.put("extraHp", skin.getExtraHp());
            ans.put("cooling", skin.getCooling());
            ans.put("price", skin.getPrice());
            if (list1.contains(skin.getId())) {
                ans.put("isBuySkin", true);
            } else {
                ans.put("isBuySkin", false);
            }
            
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("skinInfos", list);
        resp.put("record_count", list.size());
        return resp;
    }

    @Override
    public Map<String, String> buySkin(Integer skinId) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        Skin skin = skinMapper.selectById(skinId);
        map = new HashMap<>();
        if (user.getMoney() < skin.getPrice()) {
            map.put("success_message", "金币不足！！！");
            return map;
        }
        QueryWrapper<UserSkin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        
        List<UserSkin> userSkins = userSkinMapper.selectList(queryWrapper);
        
        for (UserSkin u : userSkins){
            if (u.getSkinId().equals(skinId)){
                prohibitService.addUserViolationNum(user.getId());
                map.put("success_message", "已拥有！！！");
                return map;
            }
        }
        
        UserSkin userSkin = new UserSkin(null, user.getId(), skinId);
        userSkinMapper.insert(userSkin);
        user.setMoney(user.getMoney() - skin.getPrice());
        userMapper.updateById(user);
        map.put("success_message", "success");
        return map;
    }

    @Override
    public Map<String, String> getTankSkin(Integer skinId) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        map = new HashMap<>();
        QueryWrapper<UserSkin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        
        List<UserSkin> userSkins = userSkinMapper.selectList(queryWrapper);
        
        for (UserSkin skin : userSkins) {
            if (skin.getSkinId().equals(skinId)) {
                Skin tankSkin = skinMapper.selectById(skin.getSkinId());
                map.put("success_message", "success");
                map.put("skinId", tankSkin.getId().toString());
                map.put("extraDamage", tankSkin.getExtraDamage().toString());
                map.put("extraHp", tankSkin.getExtraHp().toString());
                map.put("cooling", tankSkin.getCooling().toString());
                return map;
            }
        }
        map.put("success_message", "切勿违规！！！");
        return map;
    }

    @Override
    public Map<String, String> updateUsingSkin(Integer skinId) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        map = new HashMap<>();
        QueryWrapper<UserSkin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId()).eq("skin_id", skinId);
        
        if (!userSkinMapper.exists(queryWrapper)) {
            map.put("success_message", "切勿违规！！！");
            return map;
        }
        user.setUsingSkinId(skinId);
        userMapper.updateById(user);
        map.put("success_message", "success");
        return map;
    }
    
}
