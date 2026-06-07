package com.myweb.backend.pojo;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "web_message")
public class WebMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String background;
    private String title;

}
