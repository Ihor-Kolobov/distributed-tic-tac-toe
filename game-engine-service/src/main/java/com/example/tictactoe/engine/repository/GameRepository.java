package com.example.tictactoe.engine.repository;

import com.example.tictactoe.engine.model.Game;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Repository
public class GameRepository {

    private final ConcurrentHashMap<String, Game> store = new ConcurrentHashMap<>();

    public void save(Game game) {
        store.put(game.getGameId(), game);
    }

    public Optional<Game> findById(String gameId) {
        return Optional.ofNullable(store.get(gameId));
    }

    /** Atomically returns the existing game or inserts and returns a newly created one. */
    public Game getOrCreate(String gameId, Supplier<Game> factory) {
        return store.computeIfAbsent(gameId, id -> factory.get());
    }
}
