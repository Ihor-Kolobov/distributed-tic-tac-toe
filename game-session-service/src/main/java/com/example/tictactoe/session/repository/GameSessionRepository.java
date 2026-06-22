package com.example.tictactoe.session.repository;

import com.example.tictactoe.session.model.GameSession;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class GameSessionRepository {

    private final ConcurrentHashMap<String, GameSession> store = new ConcurrentHashMap<>();

    public void save(GameSession session) {
        store.put(session.getSessionId(), session);
    }

    public Optional<GameSession> findById(String sessionId) {
        return Optional.ofNullable(store.get(sessionId));
    }
}
