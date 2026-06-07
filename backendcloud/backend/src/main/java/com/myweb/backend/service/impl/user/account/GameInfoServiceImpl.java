package com.myweb.backend.service.impl.user.account;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.mapper.GameParameterMapper;
import com.myweb.backend.pojo.GameParameter;
import com.myweb.backend.service.user.account.GameInfoService;
import com.myweb.backend.utils.PropertiesUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;
import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

@Service
public class GameInfoServiceImpl implements GameInfoService {
    @Autowired
    private GameParameterMapper gameParameterMapper;
    @Override
    public JSONObject getGameInfo()  {
        
        return JSONObject.parseObject(JSONObject.toJSONString(gameParameterMapper.selectById(1)));
    }

    @Override
    public Map<String, String> updateGameInfo(String key, String value) {
        Map<String, String> map = new HashMap<>();
        GameParameter gameParameter = gameParameterMapper.selectById(1);
        Map mapObject = JSON.parseObject(JSON.toJSONString(gameParameter), Map.class);
        mapObject.put(key, value);
        
        GameParameter gameParameter1 = JSON.parseObject(JSON.toJSONString(mapObject), GameParameter.class);
        
        gameParameterMapper.updateById(gameParameter1);
        map.put("success_message", "success");
        return map;
    }
    
    
    
}
