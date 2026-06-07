package com.myweb.matchingsystem.service.impl;

import com.myweb.matchingsystem.service.MatchingService;
import com.myweb.matchingsystem.service.impl.utils.MatchingPool;
import org.springframework.stereotype.Service;

@Service
public class MatchingServiceImpl implements MatchingService {
    public final static MatchingPool matchingPool = new MatchingPool();

    @Override
    public String addPlayer(Integer userId, Integer rating, String difficulty) {
        matchingPool.addPlayer(userId, rating, difficulty);
        return "add Player success";
    }

    @Override
    public String removePlayer(Integer userId) {
        matchingPool.removePlayer(userId);
        return "remove Player success";
    }
}
