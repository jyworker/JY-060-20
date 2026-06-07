package com.myweb.backend.service.impl.record.getlist;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.myweb.backend.mapper.RecordMapper;
import com.myweb.backend.mapper.UserMapper;
import com.myweb.backend.pojo.Record;
import com.myweb.backend.service.record.getlist.GetRecordMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.Reader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class GetRecordMessageServiceImpl implements GetRecordMessageService {

    @Autowired
    private RecordMapper recordMapper;

    @Override
    public JSONObject getRecord(String username, Integer page) {
        IPage<Record> recordIPage = new Page<>(page, 10);

        QueryWrapper<Record> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        Integer total = Math.toIntExact(recordMapper.selectCount(wrapper));
        wrapper.orderByDesc("id");
        List<Record> records = recordMapper.selectPage(recordIPage, wrapper).getRecords();
        JSONObject resp = new JSONObject();
        List<JSONObject> items = new ArrayList<>();
        Integer cnt = (page - 1) * 10;
        for (Record record : records) {
            JSONObject item = new JSONObject();
            item.put("id", cnt ++);
            item.put("usernameA", record.getUsername());
            item.put("usernameB", record.getFriendUsername());
            item.put("difficulty", record.getDifficulty());
            item.put("mode", record.getGameMode());
            item.put("lose", record.getLoser());
            item.put("changeRating", record.getChangeRating());
            Date date = record.getGameTime();
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String s= format.format(date.getTime());//注意这里返回的是string类型
            item.put("gameTime", s);
            items.add(item);
        }

        resp.put("record", items);
        resp.put("record_count", total);

        return resp;
    }
}
