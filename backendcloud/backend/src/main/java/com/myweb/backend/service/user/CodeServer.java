package com.myweb.backend.service.user;

import java.awt.image.BufferedImage;

public interface CodeServer {
    BufferedImage createKaptcha(String uuid);
    boolean checkKaptcha(String uuid, String code);
}
