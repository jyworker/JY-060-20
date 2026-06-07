package com.myweb.backend.service.record.getlist;

import com.alibaba.fastjson.JSONObject;

public interface GetRecordMessageService {
    JSONObject getRecord(String username, Integer page);
}
