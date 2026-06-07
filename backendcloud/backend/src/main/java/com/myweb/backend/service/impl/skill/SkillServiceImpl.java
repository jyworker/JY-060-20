package com.myweb.backend.service.impl.skill;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.myweb.backend.mapper.SkillMapper;
import com.myweb.backend.mapper.UserSkillMapper;
import com.myweb.backend.mapper.UserUsingSkillMapper;
import com.myweb.backend.pojo.*;
import com.myweb.backend.service.impl.utils.UserDetailsImpl;
import com.myweb.backend.service.prohibit.ProhibitService;
import com.myweb.backend.service.skill.SkillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class SkillServiceImpl implements SkillService {
    @Autowired
    private SkillMapper skillMapper;
    @Autowired
    private UserSkillMapper userSkillMapper;
    @Autowired
    private UserUsingSkillMapper userUsingSkillMapper;
    private Map<String, String> map;
    @Autowired
    private ProhibitService prohibitService;
    
    
    @Override
    public JSONObject getAllSkillInfos(Integer page) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();


        IPage<Skill> skillIPage = new Page<>(page, 10);
        QueryWrapper<Skill> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("id");

        List<Skill> skillList = skillMapper.selectPage(skillIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();

        QueryWrapper<UserSkill> skillQueryWrapper = new QueryWrapper<>();
        skillQueryWrapper.eq("user_id", user.getId());
        List<UserSkill> userSkills = userSkillMapper.selectList(skillQueryWrapper);
        List<Integer> list1 = new ArrayList<>();

        for (UserSkill userSkill : userSkills) {
            list1.add(userSkill.getSkillId());
        }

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
            if (list1.contains(skill.getId())) {
                ans.put("skillIsBuySkill", true);                
            } else {
                ans.put("skillIsBuySkill", false);
            }
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("skillInfos", list);
        resp.put("record_count", list.size());
        return resp;
    }
    
    private int getSkillPosition(UserUsingSkill usingSkill, Integer skillId) {
        if (skillId == 1) {
            return 3;
        }
        if (skillId.equals(usingSkill.getOneSkillPosition())) {
            return 0;   
        }
        if (skillId.equals(usingSkill.getTowSkillPosition())){
            return 1;
        }
        if (skillId.equals(usingSkill.getThreeSkillPosition())) {
            return 2;
        }
        return -1;
    }

    @Override
    public JSONObject getSkillPersonInfo(Integer page) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();


        IPage<Skill> skillIPage = new Page<>(page, 10);
        QueryWrapper<Skill> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("id");

        List<Skill> skillList = skillMapper.selectPage(skillIPage, queryWrapper).getRecords();
        List<JSONObject> list = new ArrayList<>();

        QueryWrapper<UserSkill> skillQueryWrapper = new QueryWrapper<>();
        skillQueryWrapper.eq("user_id", user.getId());
        List<UserSkill> userSkills = userSkillMapper.selectList(skillQueryWrapper);
        List<Integer> list1 = new ArrayList<>();
        
        QueryWrapper<UserUsingSkill> userUsingSkillQueryWrapper = new QueryWrapper<>();
        userUsingSkillQueryWrapper.eq("user_id", user.getId());
        UserUsingSkill userUsingSkill = userUsingSkillMapper.selectOne(userUsingSkillQueryWrapper);
        
        for (UserSkill userSkill : userSkills) {
            list1.add(userSkill.getSkillId());
        }
        
        for (Skill skill : skillList) {
            JSONObject ans = new JSONObject();
            if (!list1.contains(skill.getId())) continue;
            ans.put("skillId", skill.getId());
            ans.put("skillName", skill.getSkillName());
            ans.put("skillImg", skill.getSkillImg());
            ans.put("skillDamage", skill.getDamage());
            ans.put("skillCoolingTime", skill.getCoolingTime());
            ans.put("skillExtraSpeed", skill.getExtraSpeed());
            ans.put("skillUserPosition", getSkillPosition(userUsingSkill, skill.getId()));
            list.add(ans);
        }
        JSONObject resp = new JSONObject();
        resp.put("skillInfos", list);
        resp.put("record_count", list.size());
        return resp;
    }

    @Override
    public Map<String, String> buySkill(Integer skillId) {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        
        Skill skill = skillMapper.selectById(skillId);
        map = new HashMap<>();
        
        QueryWrapper<UserSkill> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId())
                .eq("skill_id", skillId);
        
        UserSkill userSkills = userSkillMapper.selectOne(queryWrapper);
        if (userSkills != null) {
            map.put("success_message", "已拥有！！！");
            return map;
        }
        
        if (skill.getPrice() > user.getMoney() || skill.getNeedRating() > user.getRating()) {
            map.put("success_message", "您的分数不够或者金币不够！！！");
            return map;
        }
        user.setMoney(user.getMoney() - skill.getPrice());
        UserSkill userSkill = new UserSkill(null, user.getId(), skillId);
        userSkillMapper.insert(userSkill);
        map.put("success_message", "success");
        return map;
    }
    
    private UserUsingSkill setUserSkillPositionInit(UserUsingSkill userUsingSkill, Integer skillId) {
        if (userUsingSkill.getOneSkillPosition().equals(skillId)) {
            userUsingSkill.setOneSkillPosition(-1);
        }
        if (userUsingSkill.getTowSkillPosition().equals(skillId)) {
            userUsingSkill.setTowSkillPosition(-1);
        }
        if (userUsingSkill.getThreeSkillPosition().equals(skillId)) {
            userUsingSkill.setThreeSkillPosition(-1);
        }
        
        return userUsingSkill;
    }
    
    @Override
    public Map<String, String> setSkillPosition(Integer position, Integer skillId) {
        map = new HashMap<>();
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        if (position != 0 && position != 1 && position != 2) {
            prohibitService.addUserViolationNum(user.getId());
            map.put("success_message", "请勿违规");
            return map;
        }
        QueryWrapper<UserSkill> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        
        List<UserSkill> userSkills = userSkillMapper.selectList(queryWrapper);
        
        for (UserSkill userSkill : userSkills) {
            if (userSkill.getSkillId().equals(skillId)) {
                QueryWrapper<UserUsingSkill> userUsingSkillQueryWrapper = new QueryWrapper<>();
                userUsingSkillQueryWrapper.eq("user_id", user.getId());
                UserUsingSkill userUsingSkill = userUsingSkillMapper.selectOne(userUsingSkillQueryWrapper);
                userUsingSkill = setUserSkillPositionInit(userUsingSkill, skillId);
                if (position == 0) {
                    userUsingSkill.setOneSkillPosition(skillId);
                }
                if (position == 1) {
                    userUsingSkill.setTowSkillPosition(skillId);
                } 
                if (position == 2) {
                    userUsingSkill.setThreeSkillPosition(skillId);
                }
                userUsingSkillMapper.updateById(userUsingSkill);
                map.put("success_message", "success");
                return map;
            }
        }
        
        map.put("success_message", "您没有该皮肤！！");
        return map;
    }
    
    private JSONObject getSkinMessage(Integer skillId) {
        JSONObject ans = new JSONObject();
        Skill skill = skillMapper.selectById(skillId);
        ans.put("skillId", skill.getId());
        ans.put("skillImg", skill.getSkillImg());
        ans.put("skillDamage", skill.getDamage());
        ans.put("skillCoolingTime", skill.getCoolingTime());
        ans.put("skillExtraSpeed", skill.getExtraSpeed());
        ans.put("skillF", true);
        return ans;
    }
    
    @Override
    public JSONObject getNowSkillSettings() {
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        UserDetailsImpl loginUser = (UserDetailsImpl) authentication.getPrincipal();
        User user = loginUser.getUser();
        QueryWrapper<UserUsingSkill> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        UserUsingSkill userUsingSkill = userUsingSkillMapper.selectOne(queryWrapper);
        List<JSONObject> resp = new ArrayList<>();
        
        Integer sk1 = userUsingSkill.getOneSkillPosition();
        Integer sk2 = userUsingSkill.getTowSkillPosition();
        Integer sk3 = userUsingSkill.getThreeSkillPosition();
        
        JSONObject errorSkill = new JSONObject();
        errorSkill.put("skillF", false);
        
        List<Integer> skills = new ArrayList<>();
        skills.add(sk1);
        skills.add(sk2);
        skills.add(sk3);
        
        for (Integer sk: skills) {
            if (sk != -1) {
                resp.add(getSkinMessage(sk));
            } else {
                resp.add(errorSkill);
            }
        }
        resp.add(getSkinMessage(1));
        JSONObject res = new JSONObject();
        
        res.put("skillInfos", resp);
        res.put("record_count", 3);
        
        return res;
    }
}
