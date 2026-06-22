package com.example.tictactoe.engine.dto;

import com.example.tictactoe.engine.model.GameStatus;
import com.example.tictactoe.engine.model.PlayerSymbol;

public record MoveResponse(
        String gameId,
        PlayerSymbol[][] board,
        GameStatus status,
        PlayerSymbol currentPlayer,
        PlayerSymbol winner
) {}
