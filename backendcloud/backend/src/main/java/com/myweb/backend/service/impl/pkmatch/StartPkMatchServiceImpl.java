package com.myweb.backend.service.impl.pkmatch;

import com.myweb.backend.consumer.WebSocketServer;
import com.myweb.backend.service.pkmatch.StartPkMatchService;
import org.springframework.stereotype.Service;

@Service
public class StartPkMatchServiceImpl implements StartPkMatchService {
    @Override
    public String startGame(Integer aId, Integer bId, String difficulty) {
        System.out.println("Start Game:" + aId + " " + bId);
        WebSocketServer.startGame(aId, bId, difficulty);
        return null;
    }
}
