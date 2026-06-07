package com.myweb.backend.service.user.account;

import com.alibaba.fastjson.JSONObject;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Map;

public interface GameInfoService {
    JSONObject getGameInfo() throws FileNotFoundException;
    Map<String, String> updateGameInfo(String key, String value) ;
}
