package com.myweb.backend.controller.skill;

import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.service.skill.SkillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class SkillController {
    @Autowired
    private SkillService service;
    @PostMapping("/api/skill/getAllSkillInfo/")
    public JSONObject getAllSkills(@RequestParam Map<String, String> map) {
        Integer page = Integer.valueOf(map.get("page"));
        return service.getAllSkillInfos(page);
    }
    @PostMapping("/api/skill/buySkill/")
    public Map<String, String> buySkill(@RequestParam Map<String, String> map) {
        Integer skillId = Integer.valueOf(map.get("skillId"));
        return service.buySkill(skillId);
    }
    @PostMapping("/api/skill/person/skillInfo/")
    public JSONObject getPersonalSkillInfo(@RequestParam Map<String, String> map) {
        Integer page = Integer.valueOf(map.get("page"));
        return service.getSkillPersonInfo(page);
    }
    @PostMapping("/api/skill/set/skillPosition/")
    private Map<String, String> setSkillPosition(@RequestParam Map<String, String> map) {
        Integer position = Integer.valueOf(map.get("skillPosition"));
        Integer skillId = Integer.valueOf(map.get("skillId"));
        return service.setSkillPosition(position, skillId);
    }
    @PostMapping("/api/skill/get/settings/")
    private JSONObject getNowSkillSettings() {
        return service.getNowSkillSettings();
    }
}
