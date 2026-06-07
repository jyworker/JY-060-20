package com.myweb.backend.service.impl.user.webBaseMessage;


import com.myweb.backend.mapper.WebMessageMapper;
import com.myweb.backend.pojo.WebMessage;
import com.myweb.backend.service.user.webBaseMessage.WebBaseMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebBaseMessageServiceImpl implements WebBaseMessageService {
    @Autowired
    private WebMessageMapper webMessageMapper;
    
    @Override
    public Map<String, String> getWebBaseMessageInfo() {
        Map<String, String> map = new HashMap<>();
        map.put("success_message", "success");
        WebMessage webMessage = webMessageMapper.selectOne(null);
        map.put("title", webMessage.getTitle());
        map.put("background", webMessage.getBackground());
        
        return map;
    }
}
