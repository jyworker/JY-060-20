package com.myweb.backend.controller.record.getlist;

import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.service.record.getlist.GetRatingDescService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GetRatingDescController {
    @Autowired
    private GetRatingDescService getRatingDescService;
    @PostMapping("/api/get/ratinglist/")
    public JSONObject getRecord() {
        return getRatingDescService.getRatingList();
    }

}
