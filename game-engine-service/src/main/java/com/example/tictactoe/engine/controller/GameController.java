package com.example.tictactoe.engine.controller;

import com.example.tictactoe.engine.dto.GameResponse;
import com.example.tictactoe.engine.dto.MoveRequest;
import com.example.tictactoe.engine.dto.MoveResponse;
import com.example.tictactoe.engine.service.GameService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/games")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @PostMapping("/{gameId}")
    public ResponseEntity<GameResponse> createGame(@PathVariable String gameId) {
        return ResponseEntity.ok(gameService.createGame(gameId));
    }

    @PostMapping("/{gameId}/move")
    public ResponseEntity<MoveResponse> makeMove(
            @PathVariable String gameId,
            @RequestBody @Valid MoveRequest request) {
        return ResponseEntity.ok(gameService.makeMove(gameId, request));
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<GameResponse> getGame(@PathVariable String gameId) {
        return ResponseEntity.ok(gameService.getGame(gameId));
    }
}
