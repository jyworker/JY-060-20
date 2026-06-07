package com.myweb.backend.pojo;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserUsingSkill {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer userId;
    private Integer oneSkillPosition;
    private Integer towSkillPosition;
    private Integer threeSkillPosition;
}
