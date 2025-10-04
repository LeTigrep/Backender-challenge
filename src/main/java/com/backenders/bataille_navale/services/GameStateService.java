package com.backenders.bataille_navale.services;

import com.backenders.bataille_navale.entities.Game;
import com.backenders.bataille_navale.entities.GameState;
import com.backenders.bataille_navale.entities.User;
import com.backenders.bataille_navale.enums.Difficulty;
import com.backenders.bataille_navale.enums.Status;
import com.backenders.bataille_navale.repositories.IGameRepository;
import com.backenders.bataille_navale.repositories.IGameStateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Timer;
import java.util.TimerTask;

@Service
public class GameStateService implements IGameStateService {
    @Autowired
    IGameStateRepository gameStateRepository;
    @Autowired
    IGameRepository gameRepository;

    public Integer initialShips(Difficulty difficulty) {
        return switch (difficulty) {
            case easy -> 6;
            case medium -> 5;
            case difficult -> 4;
            default -> throw new IllegalStateException("Error: wrong difficulty");
        };
    }

    @Override
    public void createGameState(Game game, User currentTurn) {
        GameState gameState = new GameState();
        gameState.setGame(game);
        gameState.setRemainingShipsPlayer_1(initialShips(game.getDifficulty()));
        gameState.setRemainingShipsPlayer_2(initialShips(game.getDifficulty()));
        gameState.setStatus(Status.waiting);
        gameState.setCurrentTurn(currentTurn);
        gameState.setLastTimePlayed(LocalDateTime.now());
        gameStateRepository.save(gameState);
    }

    /**
     * Termine le jeu spécifié s'il répond aux critères de complétion.
     *
     * <p>Cette méthode vérifie le statut actuel du jeu et le nombre de navires restants pour les deux joueurs.
     * Si le jeu est en cours et qu'un des joueurs n'a plus de navires restants, le statut du jeu = completed
     * L'état du jeu mis à jour sera ensuite enregistré dans le BD.</p>
     *
     * @param game Le jeu à terminer. On utilise l'ID du jeu pour récupérer l'état actuel du jeu.
     * @return {@code true} si le jeu a été terminé avec succès ; {@code false} sinon.
     */
    //TODO("maybe put in game service i chnaged the logic and added save for game after changing endtime");
    @Override
    public void completeGame(Game game) {
        GameState gameState = gameStateRepository.findByGameId(game.getId());
        if (gameState.getStatus() == Status.in_progress &&
                (gameState.getRemainingShipsPlayer_1() == 0 || gameState.getRemainingShipsPlayer_2() == 0)) {
            gameState.setStatus(Status.completed);
            game.setEndTime(LocalDateTime.now());
            gameStateRepository.save(gameState);
            gameRepository.save(game);
        }
    }

    //TODO("maybe remove never used");
//    @Override
//    public Status getCurrentStatus(Game game) {
//        GameState gameState = gameStateRepository.findByGameId(game.getId());
//        return gameState.getStatus();
//    }
    public void switchTurn(Game game) {
        GameState gameState = gameStateRepository.findByGameId(game.getId());
        if (gameState.getStatus() == Status.in_progress) {
            User currentTurn = gameState.getCurrentTurn(); //returns the userID that just played their turn
            if (game.getPlayer_1().equals(currentTurn)) {
                gameState.setCurrentTurn(game.getPlayer_2());
            } else {
                gameState.setCurrentTurn(game.getPlayer_1());
            }
            gameState.setLastTimePlayed(LocalDateTime.now());
            gameStateRepository.save(gameState);
            startTurnTimer(game);
        }
    }

    private void startTurnTimer(Game game) {
        GameState gameState = gameStateRepository.findByGameId(game.getId());
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (gameState.getStatus() == Status.in_progress &&
                        LocalDateTime.now().isAfter(gameState.getLastTimePlayed().plusSeconds(30))) {
                    switchTurn(game);

                }
            }
        }, 30000);
    }
}
