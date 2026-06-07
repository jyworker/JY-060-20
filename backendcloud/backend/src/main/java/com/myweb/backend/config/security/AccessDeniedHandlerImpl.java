package com.myweb.backend.config.security;

import com.myweb.backend.pojo.User;
import com.myweb.backend.service.impl.utils.UserDetailsImpl;
import com.myweb.backend.service.prohibit.ProhibitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

//错误信息回显
// 权限信息
@Component
public class AccessDeniedHandlerImpl implements AccessDeniedHandler {
    @Autowired
    private ProhibitService prohibitService;
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.setCharacterEncoding("utf-8");
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter writer = response.getWriter();
        UserDetailsImpl user = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        prohibitService.addUserViolationNum(user.getUser().getId());
        writer.write("非管理员禁止访问权限不足！！！");
    }
}
