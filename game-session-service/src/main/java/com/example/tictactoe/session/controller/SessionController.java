package com.example.tictactoe.session.controller;

import com.example.tictactoe.session.dto.CreateSessionResponse;
import com.example.tictactoe.session.dto.SessionResponse;
import com.example.tictactoe.session.service.GameSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final GameSessionService gameSessionService;

    @PostMapping
    public ResponseEntity<CreateSessionResponse> createSession() {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(gameSessionService.createSession());
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<SessionResponse> getSession(@PathVariable String sessionId) {
        return ResponseEntity.ok(gameSessionService.getSession(sessionId));
    }

    @PostMapping("/{sessionId}/simulate")
    public ResponseEntity<SessionResponse> simulate(@PathVariable String sessionId) {
        return ResponseEntity.ok(gameSessionService.simulate(sessionId));
    }
}
