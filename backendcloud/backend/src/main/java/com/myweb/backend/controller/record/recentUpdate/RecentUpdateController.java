package com.myweb.backend.controller.record.recentUpdate;

import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.service.record.recentUpdate.RecentUpdateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RecentUpdateController {
    @Autowired
    private RecentUpdateService recentUpdateService;
    @PostMapping("/api/record/recentUpdate/")
    public JSONObject getRecentUpdate(@RequestParam Map<String, String> map) {
        Integer page = Integer.parseInt(map.get("page"));
        return recentUpdateService.getRecentUpdate(page);
    }
    
}
