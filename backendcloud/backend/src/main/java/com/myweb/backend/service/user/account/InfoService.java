package com.myweb.backend.service.user.account;

import com.alibaba.fastjson.JSONObject;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface InfoService {
    Map<String, String> getinfo();
    Map<String, String> updateImg(MultipartFile file);
    Map<String, String> updatePassword(String password, String newPassword, String twicePassword);
    JSONObject getSkinStoreInfo(Integer page);
}
