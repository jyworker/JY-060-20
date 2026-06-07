package com.myweb.backend.controller.user.account;

import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.service.user.account.InfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
public class InfoController {

    @Autowired
    private InfoService infoService;
    
    
    @GetMapping("/api/user/account/getinfo/")
    public Map<String, String> getinfo() {
        return infoService.getinfo();
    }
    
    @PostMapping("/api/user/account/update/photo/")
    public Map<String, String> updateImg(@RequestParam(value = "image") MultipartFile file) {
        return infoService.updateImg(file);
    }
    
    @PostMapping("/api/user/account/update/password/")
    public Map<String, String> updatePassword(@RequestParam Map<String, String> map) {
        return infoService.updatePassword(map.get("password"), map.get("newPassword"), map.get("twicePassword"));
    }
    
    @PostMapping("/api/user/account/skins/")
    public JSONObject getSkins(@RequestParam Map<String, String> map) {
        Integer page = Integer.valueOf(map.get("page"));
        return infoService.getSkinStoreInfo(page);
    }
    
}
