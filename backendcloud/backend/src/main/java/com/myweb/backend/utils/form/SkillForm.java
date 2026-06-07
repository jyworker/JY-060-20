package com.myweb.backend.utils.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SkillForm {
    private String skillName;
    private String skillImg;
    private Integer damage;
    private Float coolingTime;
    private Integer extraSpeed;
    private Integer price;
    private Integer needRating;
}
