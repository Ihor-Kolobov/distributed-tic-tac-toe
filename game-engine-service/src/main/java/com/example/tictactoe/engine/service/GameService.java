package com.example.tictactoe.engine.service;

import com.example.tictactoe.engine.dto.GameResponse;
import com.example.tictactoe.engine.dto.MoveRequest;
import com.example.tictactoe.engine.dto.MoveResponse;

public interface GameService {

    GameResponse createGame(String gameId);

    MoveResponse makeMove(String gameId, MoveRequest request);

    GameResponse getGame(String gameId);
}
