package com.myweb.backend.controller.record.getlist;

import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.mapper.UserMapper;
import com.myweb.backend.pojo.User;
import com.myweb.backend.service.record.getlist.GetRecordMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class GetRecordMessageController {
    @Autowired
    private GetRecordMessageService getRecordMessageService;
    @Autowired
    private UserMapper userMapper;

    @PostMapping("/api/get/record/")
    public JSONObject getlist(@RequestParam Map<String, String> map) {
        User user = userMapper.selectById(map.get("userid"));
        Integer page = Integer.parseInt(map.get("page"));
        System.out.println("访问了一次");
        return getRecordMessageService.getRecord(user.getUsername(), page);
    }

}
