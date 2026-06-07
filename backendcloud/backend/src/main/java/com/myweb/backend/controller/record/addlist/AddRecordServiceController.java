package com.myweb.backend.controller.record.addlist;

import com.myweb.backend.service.record.addlist.AddRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AddRecordServiceController {
    @Autowired
    private AddRecordService addRecordService;

    @PostMapping("/api/add/record/")
    public Map<String, String> addRecord(@RequestParam Map<String, String> map) {
        return addRecordService.addRecord(map);
    }
}
