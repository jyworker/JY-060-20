package com.myweb.backend.service.impl.prohibit;

import com.myweb.backend.mapper.UserMapper;
import com.myweb.backend.pojo.User;
import com.myweb.backend.service.prohibit.ProhibitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProhibitServiceImpl implements ProhibitService {

    @Autowired
    private UserMapper userMapper;
    
    @Override
    public String addUserViolationNum(Integer userId) {
        User user = userMapper.selectById(userId);
        user.setViolationNum(user.getViolationNum() + 1);
        if (user.getViolationNum() > 3) {
            user.setStatus(-1);
        }
        userMapper.updateById(user);
        return "success";
    }
    
    
    
    
    
}
