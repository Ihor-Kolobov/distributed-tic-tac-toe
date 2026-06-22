package com.example.tictactoe.engine.exception;

public class InvalidMoveException extends RuntimeException {

    public InvalidMoveException(String reason) {
        super("Invalid move: " + reason);
    }
}
