package com.myweb.backend.consumer.utils;

import com.myweb.backend.pojo.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Players {
    private User a;
    private User b;
    
    private Integer enemy_number = 15;
    
    private boolean[] st = new boolean[3];

    public Players(User a, User b) {
        this.a = a;
        this.b = b;
    }
}
