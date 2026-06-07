package com.myweb.backend.service.skill;

import com.alibaba.fastjson.JSONObject;

import java.util.Map;

public interface SkillService {
    JSONObject getAllSkillInfos(Integer page);
    JSONObject getSkillPersonInfo(Integer page);
    Map<String, String> buySkill(Integer skillId);
    Map<String, String> setSkillPosition(Integer position, Integer skillId);
    JSONObject getNowSkillSettings();
    
}
