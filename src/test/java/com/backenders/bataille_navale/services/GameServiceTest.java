package com.backenders.bataille_navale.services;

import com.backenders.bataille_navale.dto.EndGameResDTO;
import com.backenders.bataille_navale.dto.request.StartGameReqDTO;
import com.backenders.bataille_navale.dto.response.ShipDTO;
import com.backenders.bataille_navale.dto.response.StartGameResDTO;
import com.backenders.bataille_navale.entities.Game;
import com.backenders.bataille_navale.entities.GameState;
import com.backenders.bataille_navale.entities.User;
import com.backenders.bataille_navale.entities.UserGame;
import com.backenders.bataille_navale.enums.Difficulty;
import com.backenders.bataille_navale.enums.Mode;
import com.backenders.bataille_navale.enums.Status;
import com.backenders.bataille_navale.exception.games.PlayerOnGameException;
import com.backenders.bataille_navale.repositories.IGameRepository;
import com.backenders.bataille_navale.repositories.IGameStateRepository;
import com.backenders.bataille_navale.repositories.IUserGameRepository;
import com.backenders.bataille_navale.repositories.IUserRepository;
import com.backenders.bataille_navale.services.GameService;
import com.backenders.bataille_navale.services.GameStateService;
import com.backenders.bataille_navale.services.ShipService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private IGameRepository gameRepository;

    @Mock
    private IUserRepository userRepository;

    @Mock
    private GameStateService gameStateService;

    @Mock
    private ShipService shipService;

    @Mock
    private IUserGameRepository userGameRepository;

    @Mock
    private IGameStateRepository gameStateRepository;


    @InjectMocks
    private GameService gameService;

    @Test
    void startGame_WithValidPlayerAndBotMode_ShouldCreateGame() {

        StartGameReqDTO request = StartGameReqDTO.builder()
                .playerId(1)
                .mode(Mode.bot)
                .difficulty(Difficulty.easy)
                .build();

        User player = User.builder()
                .id(1)
                .username("player1")
                .bot(false)
                .build();

        User bot = User.builder()
                .id(2)
                .username("bot-123")
                .bot(true)
                .build();

        List<ShipDTO> ships = Arrays.asList(
                ShipDTO.builder().id(1).size(3).build()
        );

        Map<Integer, Integer> remainingCells = new HashMap<>();
        remainingCells.put(1, 3);

        when(userRepository.findById(1)).thenReturn(Optional.of(player));
        when(userRepository.save(any(User.class))).thenReturn(bot);
        when(shipService.getShipsPerDifficulty(any())).thenReturn(ships);
        when(gameRepository.findLatestGameByUser(anyInt())).thenReturn(Optional.empty());


        StartGameResDTO result = gameService.startGame(request);


        assertNotNull(result);
        assertEquals(Status.waiting, result.getStatus());
        assertEquals(Difficulty.easy, result.getDifficulty());
        assertTrue(result.getPlayer2().getBot());


        verify(gameRepository).save(any(Game.class));
        verify(gameStateService).createGameState(any(Game.class), eq(player));
        verify(userGameRepository, times(2)).save(any(UserGame.class));
    }

    @Test
    void startGame_WithPlayerAlreadyInGame_ShouldThrowException() {

        StartGameReqDTO request = StartGameReqDTO.builder()
                .playerId(1)
                .mode(Mode.bot)
                .difficulty(Difficulty.easy)
                .build();

        User player = User.builder()
                .id(1)
                .username("player1")
                .bot(false)
                .build();

        Game existingGame = Game.builder().id(1).build();
        GameState gameState = GameState.builder()
                .status(Status.in_progress)
                .build();

        when(userRepository.findById(1)).thenReturn(Optional.of(player));
        when(gameRepository.findLatestGameByUser(1)).thenReturn(Optional.of(existingGame));
        when(gameStateRepository.findByGameId(1)).thenReturn(gameState);


        assertThrows(PlayerOnGameException.class, () -> {
            gameService.startGame(request);
        });
    }

    @Test
    void startGame_WithInvalidPlayer_ShouldThrowException() {
        StartGameReqDTO request = StartGameReqDTO.builder()
                .playerId(999)
                .mode(Mode.bot)
                .difficulty(Difficulty.easy)
                .build();

        when(userRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            gameService.startGame(request);
        });
    }


    @Test
    void endGame_WhenGameNotFound_ShouldThrowException() {

        when(gameRepository.findById(anyInt())).thenReturn(Optional.empty());


        assertThrows(IllegalArgumentException.class, () -> {
            gameService.endGame(1, null);
        });
    }

    @Test
    void endGame_WhenGameAlreadyCompleted_ShouldThrowException() {
        Game game = Game.builder().id(1).build();
        GameState gameState = GameState.builder()
                .status(Status.completed)
                .build();

        when(gameRepository.findById(1)).thenReturn(Optional.of(game));
        when(gameStateRepository.findByGameId(1)).thenReturn(gameState);


        assertThrows(IllegalArgumentException.class, () -> {
            gameService.endGame(1, null);
        });
    }

    @Test
    void endGame_WhenPlayer1Resigns_ShouldDeclarePlayer2Winner() {
        User player1 = User.builder()
                .id(1)
                .username("player1")
                .bot(false)
                .build();

        User player2 = User.builder()
                .id(2)
                .username("player2")
                .bot(true)
                .build();

        Game game = Game.builder()
                .id(1)
                .player_1(player1)
                .player_2(player2)
                .status(Status.in_progress)
                .build();

        GameState gameState = GameState.builder()
                .remainingShipsPlayer_1(2)
                .remainingShipsPlayer_2(2)
                .status(Status.in_progress)
                .build();

        when(gameRepository.findById(1)).thenReturn(Optional.of(game));
        when(gameStateRepository.findByGameId(1)).thenReturn(gameState);


        EndGameResDTO result = gameService.endGame(1, 1);  // Player 1 resigns


        assertEquals(Status.completed, result.getStatus());
        assertEquals("Player 2 wins - Player 1 resigned", result.getMessage());
        assertEquals("player2", result.getWinner());
        assertTrue(result.getIsBot());
        verify(gameRepository).save(any(Game.class));
    }

    @Test
    void endGame_WhenInvalidPlayerResigns_ShouldThrowException() {

        User player1 = User.builder()
                .id(1)
                .username("player1")
                .build();

        User player2 = User.builder()
                .id(2)
                .username("player2")
                .build();

        Game game = Game.builder()
                .id(1)
                .player_1(player1)
                .player_2(player2)
                .build();

        GameState gameState = GameState.builder()
                .status(Status.in_progress)
                .build();

        when(gameRepository.findById(1)).thenReturn(Optional.of(game));
        when(gameStateRepository.findByGameId(1)).thenReturn(gameState);


        assertThrows(IllegalArgumentException.class, () -> {
            gameService.endGame(1, 999);  // Invalid player ID
        });
    }

    @Test
    void endGame_WhenPlayer1HasNoShips_ShouldDeclarePlayer2Winner() {
        User player1 = User.builder()
                .id(1)
                .username("player1")
                .bot(false)
                .build();

        User player2 = User.builder()
                .id(2)
                .username("player2")
                .bot(true)
                .build();

        Game game = Game.builder()
                .id(1)
                .player_1(player1)
                .player_2(player2)
                .status(Status.in_progress)
                .build();

        GameState gameState = GameState.builder()
                .remainingShipsPlayer_1(0)
                .remainingShipsPlayer_2(2)
                .status(Status.in_progress)
                .build();

        when(gameRepository.findById(1)).thenReturn(Optional.of(game));
        when(gameStateRepository.findByGameId(1)).thenReturn(gameState);


        EndGameResDTO result = gameService.endGame(1, null);

        assertEquals(Status.completed, result.getStatus());
        assertEquals("Player 2 wins - all Player 1's ships are sunk", result.getMessage());
        assertEquals("player2", result.getWinner());
        assertTrue(result.getIsBot());
        verify(gameRepository).save(any(Game.class));
    }

}