package com.myweb.backend.service.admin;


import com.alibaba.fastjson.JSONObject;
import com.myweb.backend.pojo.Skill;
import com.myweb.backend.pojo.Skin;
import com.myweb.backend.utils.form.SkillForm;
import com.myweb.backend.utils.form.SkinForm;
import com.myweb.backend.utils.form.UpdateUserForm;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface AdminService {
    JSONObject getAllUserInfo(Integer page);
    Map<String, String> updateUserStatus(Integer userId, Integer status);
    Map<String, String> updateBackground(MultipartFile file);
    Map<String, String> updateWebTitle(String title);
    Map<String, String> updateUserTankSkin(Integer userId);
    Map<String, String> updateUserRating(Integer userId, Integer score);
    Map<String, String> updateUserMoney(Integer userId);
    Map<String, String> updateUserMessage(UpdateUserForm updateUserForm);
    Map<String, String> createSkin(SkinForm skinForm);
    Map<String, String> createSkill(SkillForm skillForm);
    Map<String, String> updateSkin(Skin skin);
    Map<String, String> updateSkill(Skill skill);
    JSONObject getAllSkinInfo(Integer page);
    JSONObject getAllSkillInfo(Integer page);
    Map<String, String> uploadImg(MultipartFile file);
    Map<String, String> deleteSkin(Integer skinId);
    Map<String, String> deleteSkill(Integer skillId);
}
