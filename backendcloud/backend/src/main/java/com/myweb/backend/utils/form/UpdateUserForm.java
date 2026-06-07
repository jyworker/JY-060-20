package com.myweb.backend.utils.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserForm {
    private Integer userId;
    private Integer rating;
    private Integer money;
    private Integer violationNum;
}
