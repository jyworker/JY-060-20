package com.myweb.backend.controller.user.webBaseMessage;

import com.myweb.backend.service.user.webBaseMessage.WebBaseMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class WebBaseMessageController {
    @Autowired
    private WebBaseMessageService webBaseMessageService;
    
    @GetMapping("/api/user/getWebInfo/")
    public Map<String, String> getBaseMessageInfo() {
        return webBaseMessageService.getWebBaseMessageInfo();
    }
    
    
}
