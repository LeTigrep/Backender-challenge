package com.backenders.bataille_navale.services;

import com.backenders.bataille_navale.dto.EndGameResDTO;
import com.backenders.bataille_navale.dto.GameHistoryDTO;
import com.backenders.bataille_navale.dto.GameStatsDTO;
import com.backenders.bataille_navale.dto.request.LaunchGameReqDTO;
import com.backenders.bataille_navale.dto.request.StartGameReqDTO;
import com.backenders.bataille_navale.dto.response.LaunchGameResDTO;
import com.backenders.bataille_navale.dto.response.ShipDTO;
import com.backenders.bataille_navale.dto.response.StartGameResDTO;
import com.backenders.bataille_navale.dto.response.UserDTO;
import com.backenders.bataille_navale.entities.*;
import com.backenders.bataille_navale.enums.Difficulty;
import com.backenders.bataille_navale.enums.Rank;
import com.backenders.bataille_navale.enums.Result;
import com.backenders.bataille_navale.enums.Status;
import com.backenders.bataille_navale.exception.InvalidShotException;
import com.backenders.bataille_navale.exception.games.NotFoundPlayerException;
import com.backenders.bataille_navale.exception.games.PlayerOnGameException;
import com.backenders.bataille_navale.helpers.UserGameId;
import com.backenders.bataille_navale.mapper.UserMapper;
import com.backenders.bataille_navale.repositories.IGameRepository;
import com.backenders.bataille_navale.repositories.IGameStateRepository;
import com.backenders.bataille_navale.repositories.IUserGameRepository;
import com.backenders.bataille_navale.repositories.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


/**
 * Implémentation du service de la gestion du jeu
 * il permet de gérer les mouvements des joueurs et déterminer les gagnants
 */
@Service
public class GameService implements IGameService {


    private final IGameRepository gameRepository;
    private final IUserRepository userRepository;
    private final GameStateService gameStateService;
    private final ShipService shipService;
    private final IUserGameRepository userGameRepository;
    private final IGameStateRepository gameStateRepository;

    @Autowired
    public GameService(IGameRepository gameRepository,
                       IUserRepository userRepository,
                       GameStateService gameStateService,
                       ShipService shipService,
                       IUserGameRepository userGameRepository,
                       IGameStateRepository gameStateRepository) {
        this.gameRepository = gameRepository;
        this.userRepository = userRepository;
        this.gameStateService = gameStateService;
        this.shipService = shipService;
        this.userGameRepository = userGameRepository;
        this.gameStateRepository = gameStateRepository;
    }

    public boolean checkForTheWinner(Game game) {
        GameState gameState = game.getGameState();

        User winner = null;
        if (gameState.getRemainingShipsPlayer_1() == 0) {
            winner = game.getPlayer_1();
        } else if (gameState.getRemainingShipsPlayer_2() == 0) {
            winner = game.getPlayer_2();
        }

        if (winner != null) {
            game.setWinner(winner);
            gameRepository.save(game);
            return true;
        }

        return false;
    }

    /**
     * Gère le mouvement effectué par un joueur, met à jour l'état du jeu et vérifie si un vainqueur est détecté.
     *
     * @param game La partie en cours
     * @param move Le mouvement effectué par le joueur
     */
    @Override
    public void handleMove(Game game, Move move) {
        updateGameState(game, move);
        checkForWinner(game);
    }

    /**
     * Vérifie s'il y a un vainqueur en comptant les navires restants pour chaque joueur
     * Si tous les navires d'un joueur sont coulés, l'autre joueur est déclaré vainqueur
     *
     * @param game La partie en cours
     */
    public void checkForWinner(Game game) {
        GameState gameState = game.getGameState();
        Map<String, String> winnerMap = new HashMap<>();

        if (gameState.getRemainingShipsPlayer_1() == 0) {
            winnerMap.putIfAbsent("winner", game.getPlayer_2().getUsername());
            declareWinner(winnerMap);
        } else if (gameState.getRemainingShipsPlayer_2() == 0) {
            winnerMap.putIfAbsent("winner", game.getPlayer_1().getUsername());
            declareWinner(winnerMap);
        }
    }


    /**
     * Déclare le vainqueur d'une partie en mettant à jour la base de données avec le gagnant et en
     * sauvegardant l'état de la partie.
     * Cette méthode fait appel à getGameFromMap() pour obtenir la partie à partir de la requête,
     * puis sauvegarde la partie mise à jour.
     *
     * @param requestMap Une Map contenant les informations de la requête. Ce Map doit contenir :
     *                   - gameId : L'ID de la partie.
     *                   - winner : Le joueur gagnant de la partie (peut être "player_1" ou "player_2").
     * @return Un ResponseEntity contenant un message JSON indiquant le gagnant de la partie.
     */
    @Override
    public ResponseEntity<String> declareWinner(Map<String, String> requestMap) {
        gameRepository.save(getGameFromMap(requestMap));
        return ResponseEntity.ok("{\"message\": \" Le winner is " + requestMap.get("winner") + "\"}");
    }


    /**
     * Récupère un objet Game à partir des informations fournies dans une requête sous forme de Map.
     * La méthode recherche la partie correspondante à l'ID fourni dans la base de données.
     * Elle met à jour le gagnant de la partie en fonction des informations fournies dans la requête.
     *
     * @param requestMap Une Map contenant les informations de la requête. Cette Map doit contenir :
     *                   - gameId : L'ID de la partie à récupérer.
     *                   - winner : Le joueur gagnant de la partie (peut être "player_1" ou "player_2").
     * @return L'objet Game mis à jour avec le gagnant défini.
     * @throws RuntimeException Si la partie n'est pas trouvée dans la base de données (Game not found).
     *                          Ou si le gagnant spécifié n'est ni "player_1" ni "player_2" (Invalid winner specified).
     */
    public Game getGameFromMap(Map<String, String> requestMap) {
        // Récupérer l'ID de la partie (gameId) depuis la requête
        Integer gameId = Integer.parseInt(requestMap.get("gameId"));

        // rechercr la partie correspondante dans la base de données
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));

        // Récupérer le gagnant
        String winner = requestMap.get("winner");
        if (winner.equals("player_1")) {
            game.setWinner(game.getPlayer_1());
        } else if (winner.equals("player_2")) {
            game.setWinner(game.getPlayer_2());
        } else {
            throw new RuntimeException("Invalid winner specified");
        }
        return game;
    }

    /**
     * Met à jour l'état du jeu après un mouvement, nottament en ajustant le nombre de navires restants
     *
     * @param game La partie en cours
     * @param move Le mouvemet effectué
     */
    private void updateGameState(Game game, Move move) {
        GameState gameState = game.getGameState();

        if (move.getResult() == Result.sunk) {
            if (move.getUser().equals(game.getPlayer_1())) {
                gameState.setRemainingShipsPlayer_2(gameState.getRemainingShipsPlayer_2() - 1);
            } else {
                gameState.setRemainingShipsPlayer_1(gameState.getRemainingShipsPlayer_1() - 1);
            }
        }

        gameRepository.save(game);
    }

    private boolean isOnGame(final User user) {
        Optional<Game> latestGame = gameRepository.findLatestGameByUser(user.getId());
        if (latestGame.isEmpty()) {
            return false;
        }
        GameState gameState = gameStateRepository.findByGameId(latestGame.get().getId());
        return gameState.getStatus() != Status.completed;
        //return gameRepository.findByPlayerOnGame(user.getId()).isPresent();
    }

    private void validateUser(User user) {
        System.out.println("validateUser ");
        // validate we have a valid player
        if (user == null) {
            throw new NotFoundPlayerException();
        }
        // validate is not on game
        if (isOnGame(user)) {
            throw new PlayerOnGameException(1);
        }
    }

    private User searchUserById(Integer id, int number) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("Player " + number + " is not found by id " + id);
        }
        return user;
    }

//    private boolean isOnGame(final User user) {
//        Game game = gameRepository.find
//        return gameRepository.findby(user).isPresent();
//    }

    @Override
    public StartGameResDTO startGame(StartGameReqDTO startGameReqDTO) {
        System.out.println("start game service called ");
        System.out.println("startGameReqDTO " + startGameReqDTO.getPlayerId());
        System.out.println("startGameReqDTO " + startGameReqDTO.getMode());
        System.out.println("startGameReqDTO " + startGameReqDTO.getDifficulty());
        // receive player with validation
        //User player = userRepository.findById(startGameReqDTO.getPlayerId()).orElse(null);
        User player = userRepository.findById(startGameReqDTO.getPlayerId())
                .orElseThrow(() -> new IllegalArgumentException("User with ID " + startGameReqDTO.getPlayerId() + " not found"));
        validateUser(player);

        //bot mode
        User bot = createBotUser();
        // save a new game
        UserDTO playerDTO = UserMapper.toDTO(player);
        Difficulty difficulty = startGameReqDTO.getDifficulty();
        List<ShipDTO> ships = shipService.getShipsPerDifficulty(difficulty);
        Map<Integer, Integer> remainingCellsPerShip = new HashMap<>();
        for (ShipDTO ship : ships) {
            remainingCellsPerShip.putIfAbsent(ship.getId(), ship.getSize());
        }
        Game game = Game.builder()
                .difficulty(difficulty)
                .startTime(LocalDateTime.now())
                .player_1(player)
                .player_2(bot)
                .winner(null)
                .Ships(ships)
                .build();
        gameRepository.save(game);
        // save the new game state
        gameStateService.createGameState(game, player); //game state status waiting and player in params will be the one to start
        // setup the userGame remaining cells per ship for the player and the bot
        createUserGameForStartGame(game, player, remainingCellsPerShip);
        createUserGameForStartGame(game, bot, remainingCellsPerShip);
        // mapping response DTO to Resp HTTP
        return StartGameResDTO.builder()
                .idGame(game.getId())
                .difficulty(game.getDifficulty())
                .startGame(game.getStartTime())
                .player1(UserMapper.toDTO(player))
                .player2(UserMapper.toDTO(bot))
                .ships(ships)
                .status(Status.waiting)
                .build();
    }


    private User createBotUser() {
        User bot = new User();
        bot.setBot(true);
        bot.setUsername("bot-" + UUID.randomUUID().toString().substring(0, 8));
        bot.setScore(0.0);
        bot.setRegistrationDate(new Date(System.currentTimeMillis()));
        bot.setUserRank(Rank.unrated);
        userRepository.save(bot);
        return bot;
    }

    private void createUserGameForStartGame(Game game, User user, Map<Integer, Integer> remainingCellsPerShip) {
        UserGame userGame = new UserGame();
        UserGameId userGameId = new UserGameId();
        userGameId.setGameId(game.getId());
        userGameId.setUserId(user.getId());
        userGame.setId(userGameId);
        userGame.setGame(game);
        userGame.setUser(user);
        userGame.setConfig(Map.of());
        userGame.setRemainingCellsPerShip(remainingCellsPerShip);
        userGameRepository.save(userGame);
//        return userGame;
    }

    @Override
    public LaunchGameResDTO launchGame(LaunchGameReqDTO launchGameReqDTO) {
        Map<String, Integer> cellContents = launchGameReqDTO.getCellContents();
        Integer gameId = launchGameReqDTO.getGameId();
        Integer userId = launchGameReqDTO.getUserId();
        GameState gameState = gameStateRepository.findByGameId(launchGameReqDTO.getGameId());
        List<ShipDTO> ships = launchGameReqDTO.getShips();
        Game game = gameRepository.findById(gameId).orElseThrow(() -> new InvalidShotException("Game with ID " + gameId + " not found."));
        User user = userRepository.findById(userId).orElseThrow(() -> new InvalidShotException("User with ID " + userId + " not found."));
        //TODO("verify the ships sent at the start are the same ones placed so verify the ships fill the correct number of cells and are either vertical or horizontale")
        UserGame userGame = userGameRepository.findUserGameByGameAndUser(game, user);
        if (userGame == null) {
            return null;
        }
        userGame.setConfig(cellContents);
        userGameRepository.save(userGame);
        // if user is bot then we create the configuration and we launch directly
        // if user is not a bot then we wait to receive their launch before we put the game status as in_progress
        User bot;
        if (game.getPlayer_1().getBot()) {
            bot = game.getPlayer_1();
        } else if (game.getPlayer_2().getBot()) {
            bot = game.getPlayer_2();
        } else {
            //TODO("multiplayer")
            return null;
        }
        UserGame botGame = userGameRepository.findUserGameByGameAndUser(game, bot);
        if (botGame == null) {
            //TODO : error handling => the botgame should be created in start so if not found there is an issue
            return null;
        }
        Map<String, Integer> botConfig = createBotBoard(ships);
        botGame.setConfig(botConfig);
        userGameRepository.save(botGame);
        UserDTO userDTO = UserMapper.toDTO(user);
        gameState.setStatus(Status.in_progress);
        gameRepository.save(game);
        return LaunchGameResDTO.builder()
                .status(Status.in_progress)
                .gameId(game.getId())
                .difficulty(game.getDifficulty())
                .startGame(game.getStartTime())
                .player1(userDTO)
                .player2(UserMapper.toDTO(bot))
                .player1_board(cellContents)
                .player2_board(botConfig)
                .ships(ships)
                .nextTurn(userDTO)
                .build();
    }

    //    private Map<String, Integer> createBotBoard(List<ShipDTO> ships) {
//        Map<String, Integer> occupiedPositions = new HashMap<>();
//        for (ShipDTO ship : ships) {
//            System.out.println("placing ship " + ship.getId());
//            String position = generateRandomCoordinate();
//            while (occupiedPositions.containsKey(position) &&
//                    !placeShipHorizontally(ship, position, occupiedPositions) &&
//                    !placeShipVertically(ship, position, occupiedPositions)
//            ) {
//                position = generateRandomCoordinate();
//            }
//            System.out.println("placing ship  " + ship.getId() + " in posiiton " + position);
//        }
//        return occupiedPositions;
//    }
    private Map<String, Integer> createBotBoard(List<ShipDTO> ships) {
        Map<String, Integer> occupiedPositions = new HashMap<>();
        for (ShipDTO ship : ships) {
            System.out.println("placing ship " + ship.getId());
            boolean placed = false;
            while (!placed) {
                String position = generateRandomCoordinate();
                // Attempt to place horizontally or vertically until successful
                placed = placeShipHorizontally(ship, position, occupiedPositions) ||
                        placeShipVertically(ship, position, occupiedPositions);
            }
            System.out.println("Placed ship " + ship.getId());
        }
        return occupiedPositions;
    }

    private boolean placeShipVertically(ShipDTO ship, String position, Map<String, Integer> config) {
        char positionX = position.charAt(0);
        int positionY = Integer.parseInt(position.substring(1));

        // Check if there’s enough space above to place the ship
        if (positionY >= ship.getSize() && isVerticalPathClear(ship, positionX, positionY, -1, config)) {
            for (int i = 0; i < ship.getSize(); i++) {
                int newPositionY = positionY - i;
                String newPosition = positionX + Integer.toString(newPositionY);
                config.put(newPosition, ship.getId());
            }
            return true;
        }

        // Check if there’s enough space below to place the ship
        if (10 - positionY >= ship.getSize() && isVerticalPathClear(ship, positionX, positionY, 1, config)) {
            for (int i = 0; i < ship.getSize(); i++) {
                int newPositionY = positionY + i;
                String newPosition = positionX + Integer.toString(newPositionY);
                config.put(newPosition, ship.getId());
            }
            return true;
        }
        return false;
    }

    private boolean placeShipHorizontally(ShipDTO ship, String position, Map<String, Integer> config) {
        char positionX = position.charAt(0);
        String positionY = position.substring(1);
        int distanceFromA = positionX - 'A';

        // Check if there’s enough space to the left
        if (distanceFromA >= ship.getSize() && isHorizontalPathClear(ship, positionX, positionY, -1, config)) {
            for (int i = 0; i < ship.getSize(); i++) {
                char newPositionX = (char) (positionX - i);
                String newPosition = newPositionX + positionY;
                config.put(newPosition, ship.getId());
            }
            return true;
        }

        // Check if there’s enough space to the right
        int distanceFromJ = 'J' - positionX;
        if (distanceFromJ >= ship.getSize() && isHorizontalPathClear(ship, positionX, positionY, 1, config)) {
            for (int i = 0; i < ship.getSize(); i++) {
                char newPositionX = (char) (positionX + i);
                String newPosition = newPositionX + positionY;
                config.put(newPosition, ship.getId());
            }
            return true;
        }
        return false;
    }

    // Helper method to check if vertical path is clear
    private boolean isVerticalPathClear(ShipDTO ship, char positionX, int positionY, int step, Map<String, Integer> config) {
        for (int i = 0; i < ship.getSize(); i++) {
            int newPositionY = positionY + (i * step);
            String newPosition = positionX + Integer.toString(newPositionY);
            if (config.containsKey(newPosition)) {
                return false; // Path is blocked
            }
        }
        return true;
    }

    // Helper method to check if horizontal path is clear
    private boolean isHorizontalPathClear(ShipDTO ship, char positionX, String positionY, int step, Map<String, Integer> config) {
        for (int i = 0; i < ship.getSize(); i++) {
            char newPositionX = (char) (positionX + (i * step));
            String newPosition = newPositionX + positionY;
            if (config.containsKey(newPosition)) {
                return false; // Path is blocked
            }
        }
        return true;
    }

    public String generateRandomCoordinate() {
        Random rand = new Random();
        int number = rand.nextInt(10) + 1;
        char letter = (char) ('A' + rand.nextInt(10));
        return letter + Integer.toString(number);
    }

//    private boolean placeShipVertically(ShipDTO ship, String position, Map<String, Integer> config) {
//        char positionX = position.charAt(0);
//        int positionY = Integer.parseInt(position.substring(1));
//        if (positionY >= ship.getSize()) {
//            for (int i = 0; i < ship.getSize(); i++) {
//                int newPositionY = positionY - i;
//                String newPosition = positionX + Integer.toString(newPositionY);
//                config.putIfAbsent(newPosition, ship.getId());
//            }
//            return true;
//        }
//
//        if (10 - positionY >= ship.getSize()) {
//            for (int i = 0; i < ship.getSize(); i++) {
//                int newPositionY = positionY + i;
//                String newPosition = positionX + Integer.toString(newPositionY);
//                config.putIfAbsent(newPosition, ship.getId());
//            }
//            return true;
//        }
//        return false;
//    }
//
//    //i am considering vertically (y)  we have numbers  and horizontally letters (x)
//    public boolean placeShipHorizontally(ShipDTO ship, String position, Map<String, Integer> config) {
//        char positionX = position.charAt(0);
//        String positionY = position.substring(1);
//        int distanceFromA = (int) positionX - (int) 'A';
//        if (distanceFromA >= ship.getSize()) {
//            for (int i = 0; i < ship.getSize(); i++) {
//                char newPositionX = (char) ((int) positionX - i);
//                String newPosition = newPositionX + positionY;
//                config.putIfAbsent(newPosition, ship.getId());
//            }
//            return true;
//        }
//
//        int distanceFromJ = (int) 'J' - (int) positionX;
//        if (distanceFromJ >= ship.getSize()) {
//            for (int i = 0; i < ship.getSize(); i++) {
//                char newPositionX = (char) ((int) positionX + i);
//                String newPosition = newPositionX + positionY;
//                config.putIfAbsent(newPosition, ship.getId());
//            }
//            return true;
//        }
//        return false;
//    }


    @Override
    public EndGameResDTO endGame(Integer gameId, Integer resigningPlayerId) {

        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found"));
        GameState gameState = gameStateRepository.findByGameId(game.getId());
        if (gameState.getStatus() == Status.completed) {
            throw new IllegalArgumentException("Game is already completed");
        }


        //This should be uncommented once we finish with lunch game
       /* if (game.getStatus() != Status.in_progress) {
            throw new IllegalArgumentException("Game is not in progress");
        }*/


        User winner = null;
        String message;
        //gameState.setRemainingShipsPlayer_1(0);
        //this line must be uncommented in order to get a result on postman since we don't have attack ships fully implemented
        //the #ships will be always the same from the start and therefore this will always return "Cannot end game - no winner determined yet"


        if (resigningPlayerId != null) {
            if (resigningPlayerId.equals(game.getPlayer_1().getId())) {
                winner = game.getPlayer_2();
                message = "Player 2 wins - Player 1 resigned";
            } else if (resigningPlayerId.equals(game.getPlayer_2().getId())) {
                winner = game.getPlayer_1();
                message = "Player 1 wins - Player 2 resigned";
            } else {
                throw new IllegalArgumentException("Invalid resigning player");
            }
        } else {
            if (gameState.getRemainingShipsPlayer_1() == 0) {
                winner = game.getPlayer_2();
                message = "Player 2 wins - all Player 1's ships are sunk";
            } else if (gameState.getRemainingShipsPlayer_2() == 0) {
                winner = game.getPlayer_1();
                message = "Player 1 wins - all Player 2's ships are sunk";
            } else {
                throw new IllegalArgumentException("Cannot end game - no winner determined yet");
            }
        }

        gameState.setStatus(Status.completed);
        game.setEndTime(LocalDateTime.now());
        game.setWinner(winner);
        gameRepository.save(game);

        gameRepository.delete(game);

        return EndGameResDTO.builder()
                .status(Status.completed)
                .message(message)
                .winner(winner.getUsername())
                .endTime(game.getEndTime())
                .remainingShipsPlayer1(gameState.getRemainingShipsPlayer_1())
                .remainingShipsPlayer2(gameState.getRemainingShipsPlayer_2())
                .isBot(winner.getBot())
                .build();
    }

    public GameStatsDTO getGameStats(Integer gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found"));

        GameState gameState = gameStateRepository.findByGameId(game.getId());


        return GameStatsDTO.builder()
                .gameId(game.getId())
                .player1Username(game.getPlayer_1().getUsername())
                .player2Username(game.getPlayer_2().getUsername())
                .remainingShipsPlayer1(gameState.getRemainingShipsPlayer_1())
                .remainingShipsPlayer2(gameState.getRemainingShipsPlayer_2())
                .startTime(game.getStartTime())
                .endTime(game.getEndTime())
                .winner(game.getWinner() != null ? game.getWinner().getUsername() : null)
                .status(gameState.getStatus())
                .isBot(game.getPlayer_1().getBot() || game.getPlayer_2().getBot())
                .build();
    }

    public List<GameHistoryDTO> getAllGamesHistory() {
        List<Game> games = gameRepository.findAllByOrderByStartTimeDesc();

        return games.stream()
                .map(game -> {
                    GameState gameState = gameStateRepository.findByGameId(game.getId());
                    return GameHistoryDTO.builder()
                            .gameId(game.getId())
                            .startTime(game.getStartTime())
                            .endTime(game.getEndTime())
                            .player1(game.getPlayer_1().getUsername())
                            .player2(game.getPlayer_2().getUsername())
                            .winner(game.getWinner() != null ? game.getWinner().getUsername() : null)
                            .status(gameState != null ? gameState.getStatus() : null)
                            .difficulty(game.getDifficulty())
                            .isBot(game.getPlayer_1().getBot() || game.getPlayer_2().getBot())
                            .build();
                })
                .collect(Collectors.toList());
    }
}
