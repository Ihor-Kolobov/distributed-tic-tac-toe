package com.example.tictactoe.session.dto;

import com.example.tictactoe.session.model.PlayerSymbol;

public record EngineMoveRequest(
        PlayerSymbol player,
        int row,
        int column
) {}
