package com.example.tictactoe.session.service;

import com.example.tictactoe.session.client.GameEngineClient;
import com.example.tictactoe.session.dto.CreateSessionResponse;
import com.example.tictactoe.session.mapper.GameSessionMapper;
import com.example.tictactoe.session.dto.EngineGameResponse;
import com.example.tictactoe.session.dto.EngineMoveResponse;
import com.example.tictactoe.session.dto.SessionResponse;
import com.example.tictactoe.session.exception.SessionNotFoundException;
import com.example.tictactoe.session.model.GameSession;
import com.example.tictactoe.session.model.GameStatus;
import com.example.tictactoe.session.model.MoveRecord;
import com.example.tictactoe.session.model.PlayerSymbol;
import com.example.tictactoe.session.model.SessionStatus;
import com.example.tictactoe.session.repository.GameSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameSessionServiceImplTest {

    @Mock
    private GameEngineClient engineClient;

    private GameSessionRepository repository;
    private GameSessionServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = new GameSessionRepository();
        service = new GameSessionServiceImpl(repository, engineClient, new GameSessionMapper());
    }

    // ── createSession ──────────────────────────────────────────────────────

    @Test
    void createSession_shouldCreateEngineGameAndStoreSession() {
        when(engineClient.createGame(anyString()))
                .thenReturn(engineGameResponse(emptyBoard(), GameStatus.IN_PROGRESS, PlayerSymbol.X, null));

        CreateSessionResponse response = service.createSession();

        assertThat(response.status()).isEqualTo(SessionStatus.CREATED);
        assertThat(response.gameStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(response.currentPlayer()).isEqualTo(PlayerSymbol.X);
        assertThat(response.winner()).isNull();
        assertThat(response.moveHistory()).isEmpty();

        Optional<GameSession> stored = repository.findById(response.sessionId());
        assertThat(stored).isPresent();
        assertThat(stored.get().getStatus()).isEqualTo(SessionStatus.CREATED);
        assertThat(stored.get().getMoveHistory()).isEmpty();
    }

    // ── getSession ─────────────────────────────────────────────────────────

    @Test
    void getSession_shouldReturnStoredSession() {
        repository.save(createdSession("s1"));

        SessionResponse response = service.getSession("s1");

        assertThat(response.sessionId()).isEqualTo("s1");
        assertThat(response.status()).isEqualTo(SessionStatus.CREATED);
        assertThat(response.gameStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(response.currentPlayer()).isEqualTo(PlayerSymbol.X);
    }

    @Test
    void getSession_shouldThrowWhenMissing() {
        assertThatThrownBy(() -> service.getSession("nonexistent"))
                .isInstanceOf(SessionNotFoundException.class);
    }

    // ── simulate ───────────────────────────────────────────────────────────

    @Test
    void simulate_shouldPlayUntilGameFinished() {
        repository.save(createdSession("s1"));

        // Deterministic sequence driven by MOVE_PRIORITY:
        //   Move 1: X plays center (1,1)
        //   Move 2: O plays first corner (0,0)
        //   Move 3: X plays second corner (0,2)  →  engine signals X_WON
        PlayerSymbol[][] afterMove1 = emptyBoard();
        afterMove1[1][1] = PlayerSymbol.X;

        PlayerSymbol[][] afterMove2 = emptyBoard();
        afterMove2[1][1] = PlayerSymbol.X;
        afterMove2[0][0] = PlayerSymbol.O;

        PlayerSymbol[][] afterMove3 = emptyBoard();
        afterMove3[1][1] = PlayerSymbol.X;
        afterMove3[0][0] = PlayerSymbol.O;
        afterMove3[0][2] = PlayerSymbol.X;

        when(engineClient.makeMove(anyString(), any()))
                .thenReturn(
                        engineMoveResponse(afterMove1, GameStatus.IN_PROGRESS, PlayerSymbol.O, null),
                        engineMoveResponse(afterMove2, GameStatus.IN_PROGRESS, PlayerSymbol.X, null),
                        engineMoveResponse(afterMove3, GameStatus.X_WON, null, PlayerSymbol.X)
                );

        SessionResponse response = service.simulate("s1");

        assertThat(response.status()).isEqualTo(SessionStatus.FINISHED);
        assertThat(response.gameStatus()).isEqualTo(GameStatus.X_WON);
        assertThat(response.winner()).isEqualTo(PlayerSymbol.X);
        assertThat(response.moveHistory()).hasSize(3);
        verify(engineClient, times(3)).makeMove(anyString(), any());
    }

    @Test
    void simulate_shouldReturnImmediatelyIfAlreadyFinished() {
        GameSession finished = GameSession.builder()
                .sessionId("s1")
                .status(SessionStatus.FINISHED)
                .gameStatus(GameStatus.X_WON)
                .currentPlayer(null)
                .winner(PlayerSymbol.X)
                .board(emptyBoard())
                .moveHistory(new ArrayList<>())
                .build();
        repository.save(finished);

        SessionResponse response = service.simulate("s1");

        assertThat(response.status()).isEqualTo(SessionStatus.FINISHED);
        verifyNoInteractions(engineClient);
    }

    @Test
    void simulate_shouldFailSessionAndRethrowWhenEngineFails() {
        repository.save(createdSession("s1"));

        when(engineClient.makeMove(anyString(), any()))
                .thenThrow(new RuntimeException("Engine unavailable"));

        assertThatThrownBy(() -> service.simulate("s1"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Engine unavailable");

        GameSession stored = repository.findById("s1").orElseThrow();
        assertThat(stored.getStatus()).isEqualTo(SessionStatus.FAILED);
    }

    @Test
    void simulate_shouldThrowWhenSessionMissing() {
        assertThatThrownBy(() -> service.simulate("nonexistent"))
                .isInstanceOf(SessionNotFoundException.class);
    }

    @Test
    void simulate_shouldNotResetMoveHistory() {
        // Session already has one recorded move: X played (0,0)
        PlayerSymbol[][] existingBoard = emptyBoard();
        existingBoard[0][0] = PlayerSymbol.X;

        List<MoveRecord> existingHistory = new ArrayList<>();
        existingHistory.add(new MoveRecord(PlayerSymbol.X, 0, 0, GameStatus.IN_PROGRESS));

        GameSession session = GameSession.builder()
                .sessionId("s1")
                .status(SessionStatus.CREATED)
                .gameStatus(GameStatus.IN_PROGRESS)
                .currentPlayer(PlayerSymbol.O)
                .winner(null)
                .board(existingBoard)
                .moveHistory(existingHistory)
                .build();
        repository.save(session);

        // O plays center (1,1), then X plays corner (0,2)  →  engine signals X_WON
        PlayerSymbol[][] afterMove1 = emptyBoard();
        afterMove1[0][0] = PlayerSymbol.X;
        afterMove1[1][1] = PlayerSymbol.O;

        PlayerSymbol[][] afterMove2 = emptyBoard();
        afterMove2[0][0] = PlayerSymbol.X;
        afterMove2[1][1] = PlayerSymbol.O;
        afterMove2[0][2] = PlayerSymbol.X;

        when(engineClient.makeMove(anyString(), any()))
                .thenReturn(
                        engineMoveResponse(afterMove1, GameStatus.IN_PROGRESS, PlayerSymbol.X, null),
                        engineMoveResponse(afterMove2, GameStatus.X_WON, null, PlayerSymbol.X)
                );

        SessionResponse response = service.simulate("s1");

        assertThat(response.status()).isEqualTo(SessionStatus.FINISHED);
        assertThat(response.moveHistory()).hasSize(3); // 1 pre-existing + 2 new
    }

    // ── helpers ────────────────────────────────────────────────────────────

    private GameSession createdSession(String sessionId) {
        return GameSession.builder()
                .sessionId(sessionId)
                .status(SessionStatus.CREATED)
                .gameStatus(GameStatus.IN_PROGRESS)
                .currentPlayer(PlayerSymbol.X)
                .winner(null)
                .board(emptyBoard())
                .moveHistory(new ArrayList<>())
                .build();
    }

    private PlayerSymbol[][] emptyBoard() {
        return new PlayerSymbol[3][3];
    }

    private EngineGameResponse engineGameResponse(
            PlayerSymbol[][] board, GameStatus status, PlayerSymbol currentPlayer, PlayerSymbol winner) {
        return new EngineGameResponse(null, board, status, currentPlayer, winner);
    }

    private EngineMoveResponse engineMoveResponse(
            PlayerSymbol[][] board, GameStatus status, PlayerSymbol currentPlayer, PlayerSymbol winner) {
        return new EngineMoveResponse(null, board, status, currentPlayer, winner);
    }
}
