package com.myweb.backend.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Skin {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String skinName;
    private String skinImg;
    private Integer extraDamage;
    private Integer extraHp;
    private Float cooling;
    private Integer price;
    private String role;
}
