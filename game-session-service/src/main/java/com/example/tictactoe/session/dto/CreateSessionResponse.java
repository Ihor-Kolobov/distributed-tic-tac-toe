package com.example.tictactoe.session.dto;

import com.example.tictactoe.session.model.GameStatus;
import com.example.tictactoe.session.model.MoveRecord;
import com.example.tictactoe.session.model.PlayerSymbol;
import com.example.tictactoe.session.model.SessionStatus;

import java.util.List;

public record CreateSessionResponse(
        String sessionId,
        SessionStatus status,
        GameStatus gameStatus,
        PlayerSymbol currentPlayer,
        PlayerSymbol winner,
        PlayerSymbol[][] board,
        List<MoveRecord> moveHistory
) {}
