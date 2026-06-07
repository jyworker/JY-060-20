package com.myweb.backend.controller.user.account;

import com.myweb.backend.service.user.CodeServer;
import com.myweb.backend.service.user.account.LoginService;
import com.myweb.backend.utils.form.LoginForm;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@RestController
public class LoginController {
    @Autowired
    private LoginService loginService;
    
    @Autowired
    private CodeServer codeServer;
    
    @PostMapping("/api/user/account/token/")
    public Map<String, String> getToken(@RequestBody LoginForm loginForm) {
        return loginService.getToken(loginForm);
    }
    
    @GetMapping("/api/kaptcha.jpg/")
    public void kaptcha(HttpServletResponse response, String uuid) throws IOException {
//       设置输出头
        response.setHeader("Cache-Control", "no-store, no-cache");
        response.setContentType("image/jpeg");
        /*获取输出流*/
        ServletOutputStream outputStream = response.getOutputStream();
        /*输出内容到浏览器*/
        ImageIO.write(codeServer.createKaptcha(uuid), "jpg", outputStream);
        IOUtils.closeQuietly(outputStream);
    }


}
