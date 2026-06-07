package com.myweb.backend.service.impl.user;

import com.myweb.backend.mapper.UserMapper;
import com.myweb.backend.pojo.User;
import com.myweb.backend.service.user.UserAddRatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserAddRatingServiceImpl implements UserAddRatingService {
    @Autowired
    private UserMapper userMapper;


    @Override
    public Map<String, String> addRating(Integer userId, Integer score) {
        Map<String, String> map = new HashMap<>();
        User user = userMapper.selectById(userId);
        
        int x = user.getRating();
        if (x + score > 5000) {
            map.put("success_message", "您的分数已经封顶！！！");
            return map;
        }
        if (x - score < 0) {
            map.put("success_message", "您不能再菜了！！！");
        }
        user.setRating(user.getRating() + score);
        map.put("success_message", "success");
        return map;
    }
}
