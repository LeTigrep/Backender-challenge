package com.backenders.bataille_navale.services;

import com.backenders.bataille_navale.dto.EndGameResDTO;
import com.backenders.bataille_navale.dto.GameHistoryDTO;
import com.backenders.bataille_navale.dto.GameStatsDTO;
import com.backenders.bataille_navale.dto.request.LaunchGameReqDTO;
import com.backenders.bataille_navale.dto.response.LaunchGameResDTO;
import com.backenders.bataille_navale.entities.Game;
import com.backenders.bataille_navale.entities.Move;
import com.backenders.bataille_navale.dto.request.StartGameReqDTO;
import com.backenders.bataille_navale.dto.response.StartGameResDTO;

import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;


/** interface pour la gestion du jeu.
 * Définit les méthodes principales pour gérer les mouvements
 * vérifier les gagnants et declarer le vainqueur
 */

public interface IGameService {
    ResponseEntity<String> declareWinner(Map<String, String> requestMap);
    void handleMove(Game game, Move move);
    StartGameResDTO startGame(StartGameReqDTO startGameReqDTO);
    EndGameResDTO endGame(Integer gameId,Integer resigningPlayerId);
    GameStatsDTO getGameStats(Integer gameId);
    LaunchGameResDTO launchGame(LaunchGameReqDTO launchGameReqDTO);
    List<GameHistoryDTO> getAllGamesHistory();
}
