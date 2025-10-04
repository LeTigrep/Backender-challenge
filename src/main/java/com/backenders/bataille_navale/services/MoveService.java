package com.backenders.bataille_navale.services;

import com.backenders.bataille_navale.dto.response.MoveDTO;
import com.backenders.bataille_navale.dto.response.ShotResDTO;
import com.backenders.bataille_navale.entities.*;
import com.backenders.bataille_navale.enums.Result;
import com.backenders.bataille_navale.entities.Game;
import com.backenders.bataille_navale.entities.Ship;
import com.backenders.bataille_navale.entities.User;
import com.backenders.bataille_navale.entities.UserGame;
import com.backenders.bataille_navale.exception.InvalidShotException;
import com.backenders.bataille_navale.mapper.MoveMapper;
import com.backenders.bataille_navale.mapper.UserMapper;
import com.backenders.bataille_navale.repositories.*;
import com.backenders.bataille_navale.repositories.IGameRepository;
import com.backenders.bataille_navale.repositories.IShipRepository;
import com.backenders.bataille_navale.repositories.IUserGameRepository;
import com.backenders.bataille_navale.repositories.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class MoveService implements IMoveService {
    private final IShipRepository shipRepository;
    private final IUserGameRepository userGameRepository;
    private final IGameRepository iGameRepository;
    private final IMoveRepository moveRepository;
    private final IUserRepository iUserRepository;
    private final IGameStateRepository gameStateRepository;
    private final GameStateService gameStateService;
    private final GameService gameService;
    private final ShipService shipService;
    @Autowired
    public MoveService(IShipRepository shipRepository,
                       IUserGameRepository userGameRepository,
                       IGameRepository iGameRepository,
                       IMoveRepository moveRepository,
                       IUserRepository iUserRepository,
                       UserService userService,
                       IGameStateRepository gameStateRepository,
                       GameStateService gameStateService,
                       GameService gameService,
                       ShipService shipService) {
        this.shipRepository = shipRepository;
        this.userGameRepository = userGameRepository;
        this.iGameRepository = iGameRepository;
        this.moveRepository = moveRepository;
        this.iUserRepository = iUserRepository;
        this.gameStateRepository = gameStateRepository;
        this.gameStateService = gameStateService;
        this.gameService = gameService;
        this.shipService = shipService;
    }
    /**
     * Exécute une action de tir dans le jeu en utilisant les coordonnées fournies par la requête,
     * et retourne le résultat en fonction de la position cible et de l'état de l'adversaire.
     *
     * @param requestMap une carte contenant les paramètres de la requête, y compris :
     *                   - "targetPosition" : la position ciblée par le tir (ex. : "A1"),
     *                   - "gameId" : l'identifiant unique de la partie,
     *                   - "userId" : l'identifiant unique du joueur effectuant le tir.
     * @return un objet {@link ShotResDTO} représentant le résultat du tir, indiquant si le tir
     *         est un succès, un échec ou si un navire a été coulé.
     *         si mode bot, la reponse contiendra le tir du bot et le résultat de son tir
     * @throws InvalidShotException si la position a déjà été attaquée, si le tir est hors de la grille,
     *                              ou si les informations du jeu ou du joueur sont invalides.
     *
     * <p>Fonctionnement de la méthode :</p>
     * <ul>
     *     <li>Extraction de la position cible, de l'identifiant de la partie, et de l'identifiant du joueur depuis la requête.</li>
     *     <li>Récupération de la partie et du joueur dans le référentiel. Identification de l'adversaire dans la partie.</li>
     *     <li>Vérification que la position cible est bien dans la grille. Sinon, une exception est levée.</li>
     *     <li>Chargement de la configuration de la grille de l'adversaire pour identifier la présence éventuelle d'un navire à la position ciblée.</li>
     *     <li>Vérification de l'état de la position :
     *         <ul>
     *             <li>Si la position a déjà été attaquée, une exception est levée.</li>
     *             <li>Si le tir manque (position non présente dans la configuration de l'adversaire), on appelle la méthode `handleMiss`.</li>
     *             <li>Si le tir touche un navire, on appelle la méthode `handleHit` pour vérifier si le navire est entièrement coulé et mettre à jour l'état du jeu.</li>
     *         </ul>
     *     </li>*
     *     <li>Si le mode bot, <code>handleMiss</code> et <code>handleHit</code> s'occuperont d'appeler une méthode <code>botShoot</code> qui va gérer le tir du bot et le retour de la réponse <code>ShotResDTO</code>.</li>
     * </ul>
     */
    @Override
    public ShotResDTO shoot(Map<String, String> requestMap) {
        //TODO: verify the shooter is in fact allowed to participate in this game and we are not receiving the shot by a user for the wrong game
        String targetPosition = requestMap.get("targetPosition");
        Integer gameId = Integer.parseInt(requestMap.get("gameId"));
        Integer userId = Integer.parseInt(requestMap.get("userId"));

        Game game = iGameRepository.findById(gameId).orElseThrow(() -> new InvalidShotException("Game with ID " + gameId + " not found."));
        User user = iUserRepository.findById(userId).orElseThrow(() -> new InvalidShotException("User with ID " + userId + " not found."));

        User opponent = game.getPlayer_1().equals(user) ? game.getPlayer_2() : game.getPlayer_1();
        if (!isTargetPositionValid(targetPosition)) {
            throw new InvalidShotException("Shot outside the grid.");
        }
        // Retrieve the content of position in board of the opponent to determine if a ship was attacked, and if yes, which one
        UserGame opponentGame = userGameRepository.findUserGameByGameAndUser(game, opponent);
        Map<String, Integer> OpponentBoardConfiguration = opponentGame.getConfig();

        // there are 3 cases possible : position attacked , miss , hit (hit we have 2 subCases , either ship sunk or not)
        //case 1 : position already attacked by the user
        if (isPositionShot(game, user, targetPosition)) {
            throw new InvalidShotException("Position already attacked.");
        }
        gameStateService.switchTurn(game);
        //case 2 : shot is a miss => the target position is not in the config
        if (!OpponentBoardConfiguration.containsKey(targetPosition)) {
            return handleMiss(game, targetPosition, user, opponent);
        }
        // case 3 : shot is a hit => check if this is the last cell occupied by the ship and update state sunk to true if it is
        return handleHit(game, targetPosition, user, opponent, OpponentBoardConfiguration);
    }
//    public ShotResDTO OpponentShot(){
//
//    }
    /**
     * Gère le cas où un tir a manqué.
     *
     * @param game              La partie en cours.
     * @param targetPosition    La position ciblée par le tir.
     * @param user              L'utilisateur qui effectue le tir.
     * @param opponent          L'adversaire de l'utilisateur.
     * @return Un objet {@link ShotResDTO} représentant la réponse au tir
     *
     * <p>Cette méthode crée un mouvement de tir manqué et, si l'adversaire est un bot,
     * elle appelle la méthode {@link #botShoot(Game, User, Move)} pour gérer le tir
     * du bot et retourner la réponse appropriée. Sinon, elle construit et retourne
     * une réponse de tir indiquant un tir manqué.</p>
     */
    private ShotResDTO handleMiss(Game game, String targetPosition, User user, User opponent) {
        Move move = createMissMove(game, targetPosition, user);
        if (opponent.getBot()) {
            return botShoot(game, opponent, move);
        }
        return buildShotResponse(move, null, null, null);
    }
    /**
     * Gère le cas où un tir a touché un navire.
     *
     * @param game                          La partie en cours.
     * @param targetPosition                La position ciblée par le tir.
     * @param user                          L'utilisateur qui effectue le tir.
     * @param opponent                      L'adversaire de l'utilisateur.
     * @param OpponentBoardConfiguration    La configuration du plateau de l'adversaire,
     *                                       qui associe les positions des navires à leurs identifiants.
     * @return Un objet {@link ShotResDTO} représentant la réponse au tir,
     *
     * <p>Cette méthode vérifie quel navire a été touché, met à jour le nombre de cellules
     * restantes pour ce navire, et détermine si le navire a coulé. En fonction de cela,
     * elle peut renvoyer une réponse indiquant qu'il y a un gagnant ou que le navire
     * n'a pas encore coulé. Si l'adversaire est un bot, elle appelle également la méthode
     * {@link #botShoot(Game, User, Move)} pour gérer la suite du jeu.</p>
     */
    private ShotResDTO handleHit(Game game, String targetPosition, User user, User opponent, Map<String, Integer> OpponentBoardConfiguration) {
        Ship ship = shipRepository.findById(OpponentBoardConfiguration.get(targetPosition))
                .orElseThrow(() -> new InvalidShotException("Invalid Ship ID."));
        Move move = createHitMove(game, targetPosition, user);
        UserGame opponentGame = userGameRepository.findUserGameByGameAndUser(game, opponent);
        //decrease remaining cells for the attacked ship
        Map<Integer, Integer> remainingCellsMapPerShip = opponentGame.getRemainingCellsPerShip();
        int remainingCells = remainingCellsMapPerShip.get(ship.getId()) - 1;
        remainingCellsMapPerShip.put(ship.getId(), remainingCells);
        userGameRepository.save(opponentGame);
        //case 1 : ship did not sink yet => no winner
        if (remainingCells >= 1) {
            if (opponent.getBot()) {
                return botShoot(game, opponent, move);
            }
            return buildShotResponse(move, null, ship, null);
        }
        //case 2 :  ship hit => ship has sunk
        decreaseRemainingShips(game, opponent);
        // case 2. a : we have a winner
        if (gameService.checkForTheWinner(game)) {
            System.out.println("================================================= complete game in ");
            gameService.endGame(game.getId(), null);
            return buildShotResponse(move, null, ship, user);
        }
        // case b : no winner
        if (opponent.getBot()) {
            return botShoot(game, opponent, move);
        }
        return buildShotResponse(move, null, ship, null);
    }
    /**
     * Gère le tir d'un bot contre un joueur dans le cadre d'une partie.
     *
     * @param game       La partie en cours.
     * @param bot        L'utilisateur qui joue en tant que bot.
     * @param PLayerMove Le mouvement du joueur auquel le bot s'attaque.
     * @return Un objet {@link ShotResDTO} représentant la réponse au tir,
     *         qui inclut des informations sur le tir effectué,
     *         l'état du navire touché, et potentiellement le gagnant.
     *
     * <p>Cette méthode génère une position cible pour le bot et vérifie si cette
     * position a déjà été attaquée ou si elle est valide. Si elle est valide, le
     * bot vérifie si un navire de l'adversaire se trouve à cette position. Selon
     * le résultat du tir (tir manqué ou tir réussi), la méthode construit une
     * réponse appropriée.</p>
     *
     * <p>En cas de tir réussi, la méthode met à jour le nombre de cellules restantes
     * pour le navire touché. Si le navire coule, elle vérifie si cela entraîne une
     * victoire pour le bot.</p>
     */
    private ShotResDTO botShoot(Game game, User bot, Move PLayerMove) {
        System.out.println("==================================== botShoot called");
//        try {
        String targetPosition;
        User opponent = PLayerMove.getUser();
        do {
            targetPosition = generateBotTargetPosition(game, bot ,opponent );
        } while (isPositionShot(game, bot, targetPosition) || !isTargetPositionValid(targetPosition));
        System.out.println("==================================== bot will attack position " + targetPosition);

        System.out.println("==================================== got the player because needed ");

        //Retrieve the current board configuration of the opponent  to check if there is a ship in it
        UserGame opponentGame = userGameRepository.findUserGameByGameAndUser(game, opponent);
        System.out.println("==================================== got the user game because needed  ");
//            String OpponentBoardConfigurationJson =
        Map<String, Integer> OpponentBoardConfiguration = opponentGame.getConfig();
//             new ObjectMapper().readValue(OpponentBoardConfigurationJson, Map.class);
        System.out.println("==================================== opponent board to see if bot attack is successful  " + OpponentBoardConfiguration);

        gameStateService.switchTurn(game);
        System.out.println("==================================== switched turns  ");


        //case 1 : shot is a miss => meaning the position is not in the opponentBoardConfiguration
        if (!OpponentBoardConfiguration.containsKey(targetPosition)) {
            System.out.println("==================================== bot shot is a miss  ");
            Move move = createMissMove(game, targetPosition, bot);
            return buildShotResponse(PLayerMove, move, null, null);
        }

        // case 2 : shot is a hit  => determine which ship was attacked
        System.out.println("==================================== bot shot is a hit now determine the ship  ");
        Optional<Ship> optionalShip = shipRepository.findById(OpponentBoardConfiguration.get(targetPosition));
        if (optionalShip.isEmpty()) {
            throw new InvalidShotException("Invalid Ship ID.");
        }
        Ship ship = optionalShip.get();
        System.out.println("====================================  ship  attacked of id  " + ship.getId());

        Move move = createHitMove(game, targetPosition, bot);
        //decrease remaining cells for the attacked ship
        System.out.println("====================================  decrease remaining cells");
        Map<Integer, Integer> remainingCellsMapPerShip = opponentGame.getRemainingCellsPerShip();
        System.out.println("====================================  decrease remaining cells" + remainingCellsMapPerShip);
        int remainingCells = remainingCellsMapPerShip.get(ship.getId()) - 1;
        System.out.println("====================================  for ship " + ship.getId() + " we have left cells " + remainingCells);

        remainingCellsMapPerShip.put(ship.getId(), remainingCells);
        userGameRepository.save(opponentGame);


        //case 2.1 : ship did not sink
        if (remainingCells >= 1) {
            System.out.println("==================================== ship did not sink");
            return buildShotResponse(PLayerMove, move, ship, null);
        }

        //case 2.2 : ship has sunk => decrease remaining ships in gameState for this player
        System.out.println("==================================== ship did  sink => decrease remaining ships");
        decreaseRemainingShips(game, opponent);
        System.out.println("==================================== remaining ships for bot opponent");


        // case a :  we have a winner
        //TODO : clean up the return dto to indicate bot is a winner
        if (gameService.checkForTheWinner(game)) {
            gameService.endGame(game.getId(), null);
            return buildShotResponse(PLayerMove, move, ship, bot);
        }
        //case b : no winner
        return buildShotResponse(PLayerMove, move, ship, null);
//        } catch (JsonProcessingException e) {
//            throw new RuntimeException(e);
//        }
    }

    private boolean isTargetPositionValid(String targetPosition) {
        char y = targetPosition.charAt(0);
        if (Character.isLetter(y) && y >= 'A' && y <= 'J') {
            int x = Integer.parseInt(targetPosition.substring(1));
            return (x <= 10 && x >= 1);
        }
        return false;
    }

    private ShotResDTO buildShotResponse(Move playerMove, Move botMove, Ship ship, User winner) {
        Game game = playerMove.getGame();
        User player = playerMove.getUser();
        ShotResDTO.ShotResDTOBuilder shotResponseBuilder = ShotResDTO.builder()
                .difficulty(game.getDifficulty())
                .playerMove(MoveMapper.toDTO(playerMove, ship))
                .gameId(game.getId())
                .player(UserMapper.toDTO(player));
        if (botMove != null) {
            shotResponseBuilder.botMove(MoveMapper.toDTO(botMove, ship));
            shotResponseBuilder.nextTurn(UserMapper.toDTO(player));
        } else {
            User nextTurn = playerMove.getGame().getPlayer_1().equals(player)
                    ? playerMove.getGame().getPlayer_2()
                    : playerMove.getGame().getPlayer_1();
            shotResponseBuilder.nextTurn(UserMapper.toDTO(nextTurn));
        }
        if (winner != null) {
            shotResponseBuilder.winner(UserMapper.toDTO(winner));
        }
        return shotResponseBuilder.build();
    }

    private String generateBotTargetPosition(Game game, User bot , User opponent) {
        List<Move> botMoves = moveRepository.findByGameAndUser(game, bot);
        if (botMoves == null || botMoves.isEmpty()) {
            return gameService.generateRandomCoordinate();
        }
        Optional<Move> lastHitMoveOptional = botMoves.stream()
                .filter(move -> move.getResult() == Result.hit)
                .max(Comparator.comparing(Move::getMove_time));
        if (lastHitMoveOptional.isEmpty()) {
            return gameService.generateRandomCoordinate();
        }
        //check if the ship that got hit last is the one that sunk, in that case the next position is random again
        Move lastHitMove = lastHitMoveOptional.get();
        UserGame opponentGame = userGameRepository.findUserGameByGameAndUser(game, opponent);
        Map<String, Integer> botBoardConfiguration = opponentGame.getConfig();
        if(botBoardConfiguration.get(lastHitMove.getTargetPosition()) == 0 ){
        // this means the ship sank so the next position is random again
            return gameService.generateRandomCoordinate();
        }
        String lastPosition = lastHitMove.getTargetPosition();
        char column = lastPosition.charAt(0);
        int row = Integer.parseInt(lastPosition.substring(1));
        int[][] offsets = {
                {-1, 0},
                {0, -1},
                {0, 1},
                {1, 0}
        };
        //TODO("make offset selection random to make bot even more unpredictable")
        for (int[] offset : offsets) {
            char newColumn = (char) ((int) column + offset[0]);
            int newRow = row + offset[1];
            String newPosition = newColumn + Integer.toString(newRow);
            //  check if position is inside grid
            if (isTargetPositionValid(newPosition) && !isPositionShot(game, bot, newPosition)) {
                return newPosition;
            }
        }
        return gameService.generateRandomCoordinate();
    }

    private boolean isPositionShot(Game game, User user, String position) {
        Move move = moveRepository.findByGameAndUserAndTargetPosition(game, user, position);
        return move != null;
    }

    private void decreaseRemainingShips(Game game, User user) {
        GameState gameState = gameStateRepository.findByGameId(game.getId());
        if (game.getPlayer_1().equals(user)) {
            gameState.setRemainingShipsPlayer_1(gameState.getRemainingShipsPlayer_1() - 1);
        } else {
            gameState.setRemainingShipsPlayer_2(gameState.getRemainingShipsPlayer_2() - 1);
        }
        gameStateRepository.save(gameState);
    }

    private Move createMissMove(Game game, String targetPosition, User attacker) {
        Move move = new Move();
        move.setGame(game);
        move.setUser(attacker);
        move.setTargetPosition(targetPosition);
        move.setResult(Result.miss);
        move.setMove_time(LocalDateTime.now());
        moveRepository.save(move);
        return move;
    }

    private Move createHitMove(Game game, String targetPosition, User attacker) {
        Move move = new Move();
        move.setGame(game);
        move.setUser(attacker);
        move.setTargetPosition(targetPosition);
        move.setResult(Result.hit);
        move.setMove_time(LocalDateTime.now());
        moveRepository.save(move);
        return move;
    }


}
