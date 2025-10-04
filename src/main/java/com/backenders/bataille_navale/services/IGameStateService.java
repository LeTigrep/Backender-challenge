package com.backenders.bataille_navale.services;

import com.backenders.bataille_navale.entities.Game;
import com.backenders.bataille_navale.entities.User;

public interface IGameStateService {
    public void createGameState(Game game , User currentTurn);
    public void completeGame(Game game);
//    public Status getCurrentStatus(Game  game);
    //Bouchra :  changed the return types
//    public ResponseEntity<String> createstartGame(GameState gameState);
//    public ResponseEntity<String> completeGame(GameState gameState);
//    public ResponseEntity<String> getCurrentStatus(GameState gameState);

}
