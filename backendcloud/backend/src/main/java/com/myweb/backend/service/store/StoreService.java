package com.myweb.backend.service.store;

import com.alibaba.fastjson.JSONObject;

import java.util.Map;

public interface StoreService {
    JSONObject getSkinsStore(Integer page);
    Map<String, String> buySkin(Integer skinId);
    Map<String, String> getTankSkin(Integer skinId);
    Map<String, String> updateUsingSkin(Integer skinId);
    

    
}
