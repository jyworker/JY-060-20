package com.myweb.backend.controller.user.account;

import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.service.user.account.GameInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.FileNotFoundException;

@RestController
public class GameInfoController {
    @Autowired
    private GameInfoService gameInfoService;

    @PostMapping("/api/user/account/game/info/")
    public JSONObject getGameInfo() throws FileNotFoundException {
        return gameInfoService.getGameInfo();
    }
    
}
