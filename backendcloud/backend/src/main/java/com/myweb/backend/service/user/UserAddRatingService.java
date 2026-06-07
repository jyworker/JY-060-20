package com.myweb.backend.service.user;

import java.util.Map;

public interface UserAddRatingService {
    Map<String, String> addRating(Integer userId, Integer score);
}
