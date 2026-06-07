package com.myweb.backend.controller.store;

import com.alibaba.fastjson.JSONObject;

import com.myweb.backend.service.store.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class StoreController {
    @Autowired
    private StoreService storeService;

    @PostMapping("/api/person/getAllSkinInfo/")
    public JSONObject getStoreSkinInfo(@RequestParam Map<String, String> map) {
        Integer page = Integer.parseInt(map.get("page"));
        return storeService.getSkinsStore(page);
    }
    @PostMapping("/api/store/buy/skin/")
    public Map<String, String> updateStoreBuySkin(@RequestParam Map<String, String> map) {
        Integer skinId = Integer.valueOf(map.get("skinId"));
        return storeService.buySkin(skinId);
    }
    @PostMapping("/api/store/get/tankskin/")
    public Map<String, String> getTankSkin(@RequestParam Map<String, String> map) {
        Integer skinId = Integer.valueOf(map.get("skinId"));
        return storeService.getTankSkin(skinId);
    }
    @PostMapping("/api/store/update/usingSkin/")
    public Map<String, String> updateTankSkin(@RequestParam Map<String, String> map) {
        Integer skinId = Integer.valueOf(map.get("skinId"));
        return storeService.updateUsingSkin(skinId);
    }
}
