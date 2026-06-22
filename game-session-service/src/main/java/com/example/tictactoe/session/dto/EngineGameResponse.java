package com.example.tictactoe.session.dto;

import com.example.tictactoe.session.model.GameStatus;
import com.example.tictactoe.session.model.PlayerSymbol;

public record EngineGameResponse(
        String gameId,
        PlayerSymbol[][] board,
        GameStatus status,
        PlayerSymbol currentPlayer,
        PlayerSymbol winner
) {}
