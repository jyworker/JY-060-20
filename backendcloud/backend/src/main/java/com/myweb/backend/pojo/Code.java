package com.myweb.backend.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Code implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId("uuid")
    private String uuid;
    /**
     * 验证码
     */
    @TableField("code")
    private String code;
    /**
     * 有效期
     */
    @TableField("expires")
    private Date expires;
}
