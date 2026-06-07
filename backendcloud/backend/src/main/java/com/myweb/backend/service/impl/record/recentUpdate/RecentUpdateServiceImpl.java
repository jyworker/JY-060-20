package com.myweb.backend.service.impl.record.recentUpdate;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myweb.backend.mapper.RecentUpdateMapper;
import com.myweb.backend.pojo.RecentUpdate;
import com.myweb.backend.service.record.recentUpdate.RecentUpdateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class RecentUpdateServiceImpl implements RecentUpdateService {
    
    @Autowired
    private RecentUpdateMapper recentUpdateMapper;
    
    @Override
    public JSONObject getRecentUpdate(Integer page) {
        QueryWrapper<RecentUpdate> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("create_time").last("limit 10");
        List<RecentUpdate> recentUpdateList = recentUpdateMapper.selectList(queryWrapper);
//        List<RecentUpdate> recentUpdateList = recentUpdateMapper.selectPage(recordIPage, queryWrapper).getRecords();
        List<JSONObject> items = new ArrayList<>();
        int cnt = 0;
        for (RecentUpdate recentUpdate : recentUpdateList) {
            JSONObject item = new JSONObject();
            item.put("id", recentUpdate.getId());
            item.put("title", recentUpdate.getTitle());
            item.put("content", recentUpdate.getContent());
            Date date = recentUpdate.getCreateTime();
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String s= format.format(date.getTime());//注意这里返回的是string类型
            item.put("createTime", s);
            items.add(item);
        }
        JSONObject resp = new JSONObject();
        resp.put("record", items);
        resp.put("record_count", recentUpdateMapper.selectCount(queryWrapper));
        return resp;
    }

    @Override
    public Map<String, String> updateRecentUpdate(Map<String, String> map) {
        return null;
    }

    @Override
    public Map<String, String> deleteRecentUpdate(Integer id) {
        Map<String, String> map1 = new HashMap<>();
        
        if (id == null) {
            map1.put("success_message", "id不能为空！！！");
            return map1;
        }
        if (recentUpdateMapper.deleteById(id) == 0) {
            map1.put("success_message", "删除失败！！！");
            return map1;
        }
        recentUpdateMapper.deleteById(id);
        map1.put("success_message", "success");
        return map1;
    }

    @Override
    public Map<String, String> createRecentUpdate(Map<String, String> map) {
        Map<String, String> map1 = new HashMap<>();
        String title = map.get("title");
        String content = map.get("content");
        
        if (title == null || content == null) {
            map1.put("success_message", "标题或内容不能为空！！！");
            return map1;
        }
        RecentUpdate recentUpdate = new RecentUpdate(null, title, content, new Date());
        recentUpdateMapper.insert(recentUpdate);
        map1.put("success_message", "success");
        return map1;
    }
}
