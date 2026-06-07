package com.myweb.backend.service.impl.record.addlist;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.myweb.backend.mapper.RecordMapper;
import com.myweb.backend.mapper.UserMapper;
import com.myweb.backend.pojo.Record;
import com.myweb.backend.pojo.User;
import com.myweb.backend.service.record.addlist.AddRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AddRecordServiceImpl implements AddRecordService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RecordMapper recordMapper;


    @Override
    public Map<String, String> addRecord(Map<String, String> map) {
        Map<String,String> resp = new HashMap<>();
        System.out.println(map);
        String usernameA = map.get("usernameA");
        String usernameB = map.get("usernameB");
        String difficulty = map.get("difficulty");
        String mode = map.get("mode");
        String lose = map.get("loser");
        String win_loser = map.get("win_loser");
        
        
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", usernameA);
        User user = userMapper.selectOne(queryWrapper);
        Integer changeRating = 0;
        Random random = new Random();
        if ("simple".equals(difficulty)) {
            changeRating = random.nextInt(11) + 10;
        } else if ("normal".equals(difficulty)) {
            changeRating = random.nextInt(21) + 10;
        } else if ("hard".equals(difficulty)) {
            changeRating = random.nextInt(31) + 10;
        }
        
        if ("win".equals(win_loser)) {
            Integer a = user.getRating();
            user.setRating(a + changeRating);
            userMapper.updateById(user);
        } else if ("loser".equals(win_loser)) {
            Integer a = user.getRating();
            user.setRating(a - changeRating);
            changeRating = -changeRating;
            userMapper.updateById(user);
        }
        
        Record record = new Record(
                null, usernameA, usernameB,difficulty, 
                mode, lose, changeRating,new Date()
        );
        recordMapper.insert(record);
        resp.put("errormessage", "success");
        return resp;
    }
}
