package com.myweb.backend.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Skill {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String skillName;
    private String skillImg;
    private Integer damage;
    private Float coolingTime; //单位秒
    private Integer extraSpeed;
    private Integer price;
    private Integer needRating;
}
