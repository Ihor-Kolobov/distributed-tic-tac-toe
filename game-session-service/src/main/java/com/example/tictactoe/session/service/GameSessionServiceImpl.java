package com.example.tictactoe.session.service;

import com.example.tictactoe.session.client.GameEngineClient;
import com.example.tictactoe.session.dto.CreateSessionResponse;
import com.example.tictactoe.session.dto.EngineGameResponse;
import com.example.tictactoe.session.dto.EngineMoveRequest;
import com.example.tictactoe.session.dto.EngineMoveResponse;
import com.example.tictactoe.session.dto.SessionResponse;
import com.example.tictactoe.session.exception.SessionNotFoundException;
import com.example.tictactoe.session.mapper.GameSessionMapper;
import com.example.tictactoe.session.model.GameSession;
import com.example.tictactoe.session.model.GameStatus;
import com.example.tictactoe.session.model.MoveRecord;
import com.example.tictactoe.session.model.PlayerSymbol;
import com.example.tictactoe.session.model.SessionStatus;
import com.example.tictactoe.session.repository.GameSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GameSessionServiceImpl implements GameSessionService {

    private static final int[][] MOVE_PRIORITY = {
            {1, 1},                               // center
            {0, 0}, {0, 2}, {2, 0}, {2, 2},       // corners
            {0, 1}, {1, 0}, {1, 2}, {2, 1}        // edges
    };

    private final GameSessionRepository repository;
    private final GameEngineClient engineClient;
    private final GameSessionMapper mapper;

    @Override
    public CreateSessionResponse createSession() {
        String sessionId = UUID.randomUUID().toString();
        EngineGameResponse engineResponse = engineClient.createGame(sessionId);

        GameSession session = GameSession.builder()
                .sessionId(sessionId)
                .status(SessionStatus.CREATED)
                .gameStatus(engineResponse.status())
                .currentPlayer(engineResponse.currentPlayer())
                .winner(engineResponse.winner())
                .board(engineResponse.board())
                .moveHistory(new ArrayList<>())
                .build();

        repository.save(session);
        return mapper.toCreateSessionResponse(session);
    }

    @Override
    public SessionResponse getSession(String sessionId) {
        GameSession session = repository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId));
        return mapper.toSessionResponse(session);
    }

    @Override
    public SessionResponse simulate(String sessionId) {
        GameSession session = repository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId));

        synchronized (session) {
            if (session.getStatus() == SessionStatus.FINISHED) {
                return mapper.toSessionResponse(session);
            }

            session.setStatus(SessionStatus.SIMULATING);
            repository.save(session);

            try {
                while (!isFinishedGameStatus(session.getGameStatus())) {
                    PlayerSymbol movingPlayer = session.getCurrentPlayer();
                    int[] cell = findNextMove(session.getBoard());

                    EngineMoveResponse response = engineClient.makeMove(sessionId, buildMoveRequest(movingPlayer, cell));

                    session.getMoveHistory().add(new MoveRecord(movingPlayer, cell[0], cell[1], response.status()));

                    applyEngineResponseToSession(session, response);
                    repository.save(session);
                }

                session.setStatus(SessionStatus.FINISHED);
                repository.save(session);
                return mapper.toSessionResponse(session);

            } catch (RuntimeException e) {
                session.setStatus(SessionStatus.FAILED);
                repository.save(session);
                throw e;
            }
        }
    }

    private int[] findNextMove(PlayerSymbol[][] board) {
        for (int[] cell : MOVE_PRIORITY) {
            if (isEmptyCell(board, cell[0], cell[1])) {
                return cell;
            }
        }
        throw new IllegalStateException("No legal move available while game is still IN_PROGRESS");
    }

    private boolean isEmptyCell(PlayerSymbol[][] board, int row, int col) {
        return board[row][col] == null;
    }

    private EngineMoveRequest buildMoveRequest(PlayerSymbol player, int[] cell) {
        return new EngineMoveRequest(player, cell[0], cell[1]);
    }

    private void applyEngineResponseToSession(GameSession session, EngineMoveResponse response) {
        session.setBoard(response.board());
        session.setGameStatus(response.status());
        session.setCurrentPlayer(response.currentPlayer());
        session.setWinner(response.winner());
    }

    private boolean isFinishedGameStatus(GameStatus status) {
        return status != GameStatus.IN_PROGRESS;
    }
}
