package com.example.tictactoe.session.mapper;

import com.example.tictactoe.session.dto.CreateSessionResponse;
import com.example.tictactoe.session.dto.SessionResponse;
import com.example.tictactoe.session.model.GameSession;
import org.springframework.stereotype.Component;

@Component
public class GameSessionMapper {

    public CreateSessionResponse toCreateSessionResponse(GameSession session) {
        return new CreateSessionResponse(
                session.getSessionId(),
                session.getStatus(),
                session.getGameStatus(),
                session.getCurrentPlayer(),
                session.getWinner(),
                session.getBoard(),
                session.getMoveHistory()
        );
    }

    public SessionResponse toSessionResponse(GameSession session) {
        return new SessionResponse(
                session.getSessionId(),
                session.getStatus(),
                session.getGameStatus(),
                session.getCurrentPlayer(),
                session.getWinner(),
                session.getBoard(),
                session.getMoveHistory()
        );
    }
}
