package com.myweb.backend.utils.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SkinForm {
    private String skinName;
    private String skinImg;
    private Integer extraDamage;
    private Integer extraHp;
    private Float cooling;
    private Integer price;
    private String role;
}
