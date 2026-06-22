package com.example.tictactoe.engine.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Game {

    private String gameId;
    private PlayerSymbol[][] board;
    private GameStatus status;
    private PlayerSymbol currentPlayer;
    private PlayerSymbol winner;
}
