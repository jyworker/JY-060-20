package com.myweb.backend.service.user.account;

import com.myweb.backend.utils.form.LoginForm;

import java.util.Map;

public interface LoginService {
    Map<String, String> getToken(LoginForm loginForm);
}
