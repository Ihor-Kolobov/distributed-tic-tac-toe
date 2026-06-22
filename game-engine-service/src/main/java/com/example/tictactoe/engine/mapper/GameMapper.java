package com.example.tictactoe.engine.mapper;

import com.example.tictactoe.engine.dto.GameResponse;
import com.example.tictactoe.engine.dto.MoveResponse;
import com.example.tictactoe.engine.model.Game;
import org.springframework.stereotype.Component;

@Component
public class GameMapper {

    public GameResponse toGameResponse(Game game) {
        return new GameResponse(
                game.getGameId(),
                game.getBoard(),
                game.getStatus(),
                game.getCurrentPlayer(),
                game.getWinner()
        );
    }

    public MoveResponse toMoveResponse(Game game) {
        return new MoveResponse(
                game.getGameId(),
                game.getBoard(),
                game.getStatus(),
                game.getCurrentPlayer(),
                game.getWinner()
        );
    }
}
