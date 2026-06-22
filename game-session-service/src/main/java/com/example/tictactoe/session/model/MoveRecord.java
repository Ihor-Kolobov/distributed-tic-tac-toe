package com.example.tictactoe.session.model;

public record MoveRecord(
        PlayerSymbol player,
        int row,
        int column,
        GameStatus resultingStatus
) {}
