package com.backenders.bataille_navale.controllers;

import com.backenders.bataille_navale.dto.GameHistoryDTO;
import com.backenders.bataille_navale.dto.request.LaunchGameReqDTO;
import com.backenders.bataille_navale.dto.GameStatsDTO;
import com.backenders.bataille_navale.dto.EndGameResDTO;
import com.backenders.bataille_navale.dto.request.StartGameReqDTO;
import com.backenders.bataille_navale.entities.Game;
import com.backenders.bataille_navale.entities.Move;
import com.backenders.bataille_navale.entities.User;
import com.backenders.bataille_navale.repositories.IGameRepository;
import com.backenders.bataille_navale.repositories.IUserRepository;
import com.backenders.bataille_navale.services.IGameService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@RestController     // controller REST
@RequestMapping("/bataille_navale")    // route du controller
@CrossOrigin(originPatterns = {"http://localhost:3000/"})
@Slf4j

public class GameController {
    private final IGameService gameService;
    private final IGameRepository gameRepository;
    private final IUserRepository userRepository;

    @Autowired
    public GameController(IGameService gameService, IGameRepository gameRepository, IUserRepository userRepository) {
        this.gameService = gameService;
        this.gameRepository = gameRepository;
        this.userRepository = userRepository;
    }


    @PostMapping("/vainqueur")
    public ResponseEntity<String> declareWinner(@RequestBody Map<String, String> requestMap) {
        return gameService.declareWinner(requestMap);  // Appel au service
    }

    // Gestion d'un mouvement (tir)
    @PostMapping("/move")
    public ResponseEntity<String> handleMove(@RequestBody Map<String, String> requestMap) {
        // Extraire les informations du jeu et du mouvement depuis la requête
        Integer gameId = Integer.parseInt(requestMap.get("gameId"));
        Integer userId = Integer.parseInt(requestMap.get("userId"));
        String targetPosition = requestMap.get("targetPosition");

        // Récupérer l'entité Game à partir de gameId
        Game game = gameRepository.findById(gameId).orElseThrow(() -> new RuntimeException("Game not found"));

        // Récupérer l'utilisateur à partir de userId
        User player = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        // Créer un mouvement (tir)
        Move move = new Move();
        move.setGame(game);
        move.setUser(player);
        move.setTargetPosition(targetPosition);

        // Appel à handleMove pour traiter le mouvement (tir)
        gameService.handleMove(game, move);

        return ResponseEntity.ok("Move processed and game state updated.");
    }

    @PostMapping("/start")
    public ResponseEntity<?> startGame(@RequestBody @Valid StartGameReqDTO startGameReqDTO) {
        try {
            return ResponseEntity.ok(gameService.startGame(startGameReqDTO));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", ex.getMessage())
                    );
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", ex.getMessage())
                    );
        }
    }

    @PostMapping("/launch")
    public ResponseEntity<?> launchGame(@RequestBody @Valid LaunchGameReqDTO launchGameReqDTO) {
        try {
            return ResponseEntity.ok(gameService.launchGame(launchGameReqDTO));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", ex.getMessage())
                    );
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", ex.getMessage())
                    );
        }
    }
    public ResponseEntity<?> endGame() {
        return null;
    }


    @PostMapping("/game/{gameId}/end")
    public ResponseEntity<?> endGame(@PathVariable Integer gameId,@RequestBody(required = false) Map<String, Integer> request) {
        try {
            Integer resigningPlayerId = request != null ? request.get("resigningPlayerId") : null;

            return ResponseEntity.ok(gameService.endGame(gameId,resigningPlayerId));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/game/{gameId}/stats")
    public ResponseEntity<?> getGameStats(@PathVariable Integer gameId) {
        try {
            GameStatsDTO stats = gameService.getGameStats(gameId);
            return ResponseEntity.ok(stats);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", ex.getMessage()));
        }
    }
    @GetMapping("/history")
    public ResponseEntity<List<GameHistoryDTO>> getAllGamesHistory() {
        try {
            List<GameHistoryDTO> history = gameService.getAllGamesHistory();
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    

}

