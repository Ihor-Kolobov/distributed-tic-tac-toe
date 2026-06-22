package com.example.tictactoe.engine.service;

import com.example.tictactoe.engine.dto.GameResponse;
import com.example.tictactoe.engine.dto.MoveRequest;
import com.example.tictactoe.engine.dto.MoveResponse;
import com.example.tictactoe.engine.exception.GameAlreadyFinishedException;
import com.example.tictactoe.engine.exception.GameNotFoundException;
import com.example.tictactoe.engine.exception.InvalidMoveException;
import com.example.tictactoe.engine.mapper.GameMapper;
import com.example.tictactoe.engine.model.Game;
import com.example.tictactoe.engine.model.GameStatus;
import com.example.tictactoe.engine.model.PlayerSymbol;
import com.example.tictactoe.engine.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;
    private final GameMapper gameMapper;

    @Override
    public GameResponse createGame(String gameId) {
        Game game = gameRepository.getOrCreate(gameId, () -> newGame(gameId));
        return gameMapper.toGameResponse(game);
    }

    @Override
    public GameResponse getGame(String gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));
        return gameMapper.toGameResponse(game);
    }

    @Override
    public MoveResponse makeMove(String gameId, MoveRequest request) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));

        synchronized (game) {
            validateMove(game, request);
            applyMove(game, request);
            updateGameStatus(game, request.player());
            gameRepository.save(game);
            return gameMapper.toMoveResponse(game);
        }
    }

    private Game newGame(String gameId) {
        return Game.builder()
                .gameId(gameId)
                .board(new PlayerSymbol[3][3])
                .status(GameStatus.IN_PROGRESS)
                .currentPlayer(PlayerSymbol.X)
                .winner(null)
                .build();
    }

    private void validateMove(Game game, MoveRequest request) {
        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            throw new GameAlreadyFinishedException(game.getGameId());
        }
        if (game.getCurrentPlayer() != request.player()) {
            throw new InvalidMoveException("it is " + game.getCurrentPlayer() + "'s turn");
        }
        if (game.getBoard()[request.row()][request.column()] != null) {
            throw new InvalidMoveException(
                    "cell (" + request.row() + ", " + request.column() + ") is already occupied");
        }
    }

    private void applyMove(Game game, MoveRequest request) {
        game.getBoard()[request.row()][request.column()] = request.player();
    }

    private void updateGameStatus(Game game, PlayerSymbol lastPlayer) {
        PlayerSymbol winner = detectWinner(game.getBoard());
        if (winner != null) {
            game.setWinner(winner);
            game.setStatus(winner == PlayerSymbol.X ? GameStatus.X_WON : GameStatus.O_WON);
        } else if (isBoardFull(game.getBoard())) {
            game.setStatus(GameStatus.DRAW);
        } else {
            game.setCurrentPlayer(opponent(lastPlayer));
        }
    }

    private PlayerSymbol detectWinner(PlayerSymbol[][] board) {
        for (int i = 0; i < 3; i++) {
            PlayerSymbol rowWinner = sameSymbol(board[i][0], board[i][1], board[i][2]);
            if (rowWinner != null) return rowWinner;

            PlayerSymbol colWinner = sameSymbol(board[0][i], board[1][i], board[2][i]);
            if (colWinner != null) return colWinner;
        }
        PlayerSymbol diag1 = sameSymbol(board[0][0], board[1][1], board[2][2]);
        if (diag1 != null) return diag1;

        return sameSymbol(board[0][2], board[1][1], board[2][0]);
    }

    private PlayerSymbol sameSymbol(PlayerSymbol a, PlayerSymbol b, PlayerSymbol c) {
        return (a != null && a == b && b == c) ? a : null;
    }

    private boolean isBoardFull(PlayerSymbol[][] board) {
        for (PlayerSymbol[] row : board) {
            for (PlayerSymbol cell : row) {
                if (cell == null) return false;
            }
        }
        return true;
    }

    private PlayerSymbol opponent(PlayerSymbol player) {
        return player == PlayerSymbol.X ? PlayerSymbol.O : PlayerSymbol.X;
    }
}
