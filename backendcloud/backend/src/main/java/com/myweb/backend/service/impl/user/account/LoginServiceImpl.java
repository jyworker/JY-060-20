package com.myweb.backend.service.impl.user.account;

import com.myweb.backend.pojo.Code;
import com.myweb.backend.pojo.User;
import com.myweb.backend.service.impl.utils.UserDetailsImpl;
import com.myweb.backend.service.user.CodeServer;
import com.myweb.backend.service.user.account.LoginService;
import com.myweb.backend.utils.JwtUtil;
import com.myweb.backend.utils.form.LoginForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private CodeServer codeServer;
    
    @Override
    public Map<String, String> getToken(LoginForm loginForm) {
        Map<String, String> map = new HashMap<>();
        if (!codeServer.checkKaptcha(loginForm.getUuid(), loginForm.getCode())) {
            map.put("success_message", "验证码不正确");
            //System.out.println(loginForm);
            return map;
        }
        
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(loginForm.getUsername(),loginForm.getPassword());

        Authentication authenticate = authenticationManager.authenticate(authenticationToken);//如果登录失败会自动报异常
        
        UserDetailsImpl loginuser = (UserDetailsImpl) authenticate.getPrincipal();
        
        User user = loginuser.getUser();
        String jwt = JwtUtil.createJWT(user.getId().toString());
        map.put("success_message", "success");
        map.put("token", jwt);
        return map;
    }
}
