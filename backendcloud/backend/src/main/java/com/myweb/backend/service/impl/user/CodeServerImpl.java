package com.myweb.backend.service.impl.user;

import com.google.code.kaptcha.Producer;
import com.myweb.backend.mapper.CodeMapper;
import com.myweb.backend.pojo.Code;
import com.myweb.backend.service.user.CodeServer;
import com.myweb.backend.utils.exception.RTException;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.util.Date;

@Service
public class CodeServerImpl implements CodeServer {
    
    @Autowired
    private Producer producer;
    @Autowired
    private CodeMapper codeMapper;
    @Override
    public BufferedImage createKaptcha(String uuid) {
        if (StringUtils.isEmpty(uuid)) {
            throw new RuntimeException("uuid不能空");
        }
        
        String codepdr = producer.createText();
        Code code = new Code();
        code.setCode(codepdr);
        code.setUuid(uuid);
        Date date = new Date();
        date.setMinutes(date.getMinutes() + 2);
        code.setExpires(date);
        codeMapper.insert(code);
        return producer.createImage(codepdr);
    }

    @Override
    public boolean checkKaptcha(String uuid, String code) {
        if (StringUtils.isEmpty(uuid)) {
            throw new RTException("uuid不能空");
        }
        Code codeBean = codeMapper.selectById(uuid);
        codeMapper.deleteById(uuid);

        return codeBean != null &&
                codeBean.getCode().equalsIgnoreCase(code) &&
                codeBean.getExpires().getTime() > System.currentTimeMillis();
    }
}
