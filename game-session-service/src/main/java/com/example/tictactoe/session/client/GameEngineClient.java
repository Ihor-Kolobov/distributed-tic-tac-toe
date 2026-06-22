package com.example.tictactoe.session.client;

import com.example.tictactoe.session.dto.EngineGameResponse;
import com.example.tictactoe.session.dto.EngineMoveRequest;
import com.example.tictactoe.session.dto.EngineMoveResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class GameEngineClient {

    private static final String BASE_URL = "http://game-engine-service";

    private final WebClient webClient;

    public GameEngineClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl(BASE_URL).build();
    }

    public EngineGameResponse createGame(String gameId) {
        return webClient.post()
                .uri("/games/{gameId}", gameId)
                .retrieve()
                .bodyToMono(EngineGameResponse.class)
                .block();
    }

    public EngineMoveResponse makeMove(String gameId, EngineMoveRequest request) {
        return webClient.post()
                .uri("/games/{gameId}/move", gameId)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(EngineMoveResponse.class)
                .block();
    }
}
