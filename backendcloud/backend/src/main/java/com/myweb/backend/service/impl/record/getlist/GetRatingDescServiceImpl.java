package com.myweb.backend.service.impl.record.getlist;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.myweb.backend.mapper.UserMapper;
import com.myweb.backend.pojo.Record;
import com.myweb.backend.pojo.User;
import com.myweb.backend.service.record.getlist.GetRatingDescService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GetRatingDescServiceImpl implements GetRatingDescService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public JSONObject getRatingList() {

        IPage<User> userIPage = new Page<>(1, 10);

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("rating");

        List<User> userList = userMapper.selectPage(userIPage, queryWrapper).getRecords();
        List<JSONObject> items = new ArrayList<>();
        JSONObject resps = new JSONObject();
        userList = userMapper.selectList(queryWrapper);
        int cnt = 0;
        for (User user : userList) {
            JSONObject resp = new JSONObject();
            resp.put("id", cnt ++);
            resp.put("username", user.getUsername());
            resp.put("rating", user.getRating());
            items.add(resp);
            if (cnt >= 10) break;
        }

        //System.out.println(items);

        resps.put("record", items);
        resps.put("record_count", userMapper.selectCount(null));
        return resps;
    }
}
