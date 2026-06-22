package com.example.tictactoe.session.service;

import com.example.tictactoe.session.dto.CreateSessionResponse;
import com.example.tictactoe.session.dto.SessionResponse;

public interface GameSessionService {

    CreateSessionResponse createSession();

    SessionResponse getSession(String sessionId);

    SessionResponse simulate(String sessionId);
}
