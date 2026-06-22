package com.example.tictactoe.engine.service;

import com.example.tictactoe.engine.dto.GameResponse;
import com.example.tictactoe.engine.dto.MoveRequest;
import com.example.tictactoe.engine.dto.MoveResponse;
import com.example.tictactoe.engine.exception.GameAlreadyFinishedException;
import com.example.tictactoe.engine.exception.GameNotFoundException;
import com.example.tictactoe.engine.exception.InvalidMoveException;
import com.example.tictactoe.engine.mapper.GameMapper;
import com.example.tictactoe.engine.model.GameStatus;
import com.example.tictactoe.engine.model.PlayerSymbol;
import com.example.tictactoe.engine.repository.GameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameServiceImplTest {

    private GameServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new GameServiceImpl(new GameRepository(), new GameMapper());
    }

    // ── createGame ─────────────────────────────────────────────────────────

    @Test
    void createGame_shouldCreateNewGame() {
        GameResponse response = service.createGame("g1");

        assertThat(response.gameId()).isEqualTo("g1");
        assertThat(response.status()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(response.currentPlayer()).isEqualTo(PlayerSymbol.X);
        assertThat(response.winner()).isNull();
        assertThat(response.board()).isNotNull();
        assertThat(response.board().length).isEqualTo(3);
        for (PlayerSymbol[] row : response.board()) {
            assertThat(row).hasSize(3).containsOnlyNulls();
        }
    }

    @Test
    void createGame_shouldReturnExistingGameIfAlreadyExists() {
        service.createGame("g1");
        move("g1", PlayerSymbol.X, 0, 0);

        GameResponse response = service.createGame("g1");

        assertThat(response.board()[0][0]).isEqualTo(PlayerSymbol.X);
        assertThat(response.currentPlayer()).isEqualTo(PlayerSymbol.O);
    }

    // ── makeMove ───────────────────────────────────────────────────────────

    @Test
    void makeMove_shouldApplyValidMoveAndSwitchPlayer() {
        service.createGame("g1");

        MoveResponse response = move("g1", PlayerSymbol.X, 0, 0);

        assertThat(response.board()[0][0]).isEqualTo(PlayerSymbol.X);
        assertThat(response.currentPlayer()).isEqualTo(PlayerSymbol.O);
        assertThat(response.status()).isEqualTo(GameStatus.IN_PROGRESS);
    }

    @Test
    void makeMove_shouldRejectMoveWhenWrongPlayerTurn() {
        service.createGame("g1");

        assertThatThrownBy(() -> move("g1", PlayerSymbol.O, 0, 0))
                .isInstanceOf(InvalidMoveException.class);
    }

    @Test
    void makeMove_shouldRejectOccupiedCell() {
        service.createGame("g1");
        move("g1", PlayerSymbol.X, 0, 0);

        assertThatThrownBy(() -> move("g1", PlayerSymbol.O, 0, 0))
                .isInstanceOf(InvalidMoveException.class);
    }

    @Test
    void makeMove_shouldDetectRowWin() {
        service.createGame("g1");
        // Board at end: X X X / O O _ / _ _ _
        move("g1", PlayerSymbol.X, 0, 0);
        move("g1", PlayerSymbol.O, 1, 0);
        move("g1", PlayerSymbol.X, 0, 1);
        move("g1", PlayerSymbol.O, 1, 1);
        MoveResponse response = move("g1", PlayerSymbol.X, 0, 2);

        assertThat(response.status()).isEqualTo(GameStatus.X_WON);
        assertThat(response.winner()).isEqualTo(PlayerSymbol.X);
    }

    @Test
    void makeMove_shouldDetectColumnWin() {
        service.createGame("g1");
        // O wins column 0: (0,0) (1,0) (2,0) ; X plays (0,1) (1,1) (2,2)
        move("g1", PlayerSymbol.X, 0, 1);
        move("g1", PlayerSymbol.O, 0, 0);
        move("g1", PlayerSymbol.X, 1, 1);
        move("g1", PlayerSymbol.O, 1, 0);
        move("g1", PlayerSymbol.X, 2, 2);
        MoveResponse response = move("g1", PlayerSymbol.O, 2, 0);

        assertThat(response.status()).isEqualTo(GameStatus.O_WON);
        assertThat(response.winner()).isEqualTo(PlayerSymbol.O);
    }

    @Test
    void makeMove_shouldDetectDiagonalWin() {
        service.createGame("g1");
        // X wins main diagonal: (0,0) (1,1) (2,2) ; O plays (0,1) (0,2)
        move("g1", PlayerSymbol.X, 0, 0);
        move("g1", PlayerSymbol.O, 0, 1);
        move("g1", PlayerSymbol.X, 1, 1);
        move("g1", PlayerSymbol.O, 0, 2);
        MoveResponse response = move("g1", PlayerSymbol.X, 2, 2);

        assertThat(response.status()).isEqualTo(GameStatus.X_WON);
        assertThat(response.winner()).isEqualTo(PlayerSymbol.X);
    }

    @Test
    void makeMove_shouldDetectDraw() {
        service.createGame("g1");
        // Final board: X O X / O O X / X X O  — no winner, all cells filled
        move("g1", PlayerSymbol.X, 0, 0);
        move("g1", PlayerSymbol.O, 1, 1);
        move("g1", PlayerSymbol.X, 0, 2);
        move("g1", PlayerSymbol.O, 0, 1);
        move("g1", PlayerSymbol.X, 2, 1);
        move("g1", PlayerSymbol.O, 1, 0);
        move("g1", PlayerSymbol.X, 1, 2);
        move("g1", PlayerSymbol.O, 2, 2);
        MoveResponse response = move("g1", PlayerSymbol.X, 2, 0);

        assertThat(response.status()).isEqualTo(GameStatus.DRAW);
        assertThat(response.winner()).isNull();
    }

    @Test
    void makeMove_shouldRejectMoveAfterGameFinished() {
        service.createGame("g1");
        // X wins first row
        move("g1", PlayerSymbol.X, 0, 0);
        move("g1", PlayerSymbol.O, 1, 0);
        move("g1", PlayerSymbol.X, 0, 1);
        move("g1", PlayerSymbol.O, 1, 1);
        move("g1", PlayerSymbol.X, 0, 2);

        assertThatThrownBy(() -> move("g1", PlayerSymbol.O, 2, 0))
                .isInstanceOf(GameAlreadyFinishedException.class);
    }

    // ── getGame ────────────────────────────────────────────────────────────

    @Test
    void getGame_shouldThrowWhenGameDoesNotExist() {
        assertThatThrownBy(() -> service.getGame("nonexistent"))
                .isInstanceOf(GameNotFoundException.class);
    }

    // ── helper ─────────────────────────────────────────────────────────────

    private MoveResponse move(String gameId, PlayerSymbol player, int row, int col) {
        return service.makeMove(gameId, new MoveRequest(player, row, col));
    }
}
