package com.myweb.backend.service.record.recentUpdate;

import com.alibaba.fastjson.JSONObject;

import java.util.Map;

public interface RecentUpdateService {
    JSONObject getRecentUpdate(Integer page);
    Map<String, String> updateRecentUpdate(Map<String, String> map);
    Map<String, String> deleteRecentUpdate(Integer id);
    Map<String, String> createRecentUpdate(Map<String, String> map);
}
