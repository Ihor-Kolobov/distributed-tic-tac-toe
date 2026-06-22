package com.example.tictactoe.session.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameSession {

    private String sessionId;
    private SessionStatus status;
    private GameStatus gameStatus;
    private PlayerSymbol currentPlayer;
    private PlayerSymbol winner;
    private PlayerSymbol[][] board;
    private List<MoveRecord> moveHistory;
}
