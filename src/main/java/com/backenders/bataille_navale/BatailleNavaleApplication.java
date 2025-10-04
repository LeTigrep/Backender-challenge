package com.backenders.bataille_navale;

import com.backenders.bataille_navale.entities.*;
import com.backenders.bataille_navale.enums.*;
import com.backenders.bataille_navale.helpers.UserGameId;
import com.backenders.bataille_navale.repositories.*;
import com.backenders.bataille_navale.entities.User;
import com.backenders.bataille_navale.repositories.IGameRepository;
import com.backenders.bataille_navale.repositories.IUserRepository;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BatailleNavaleApplication implements CommandLineRunner {

	@Autowired
	private PasswordEncoder encoder ;

	@Autowired
	public IUserRepository userRepository;

	@Autowired
	private IUserInfoRepository userInfoRepository;

	@Autowired
	private IGameRepository gameRepository;

	@Autowired
	private IShipRepository shipRepository;

	@Autowired
	private IUserGameRepository userGameRepository;

	@Autowired
	private IMoveRepository moveRepository;

	@Autowired
	private IGameStateRepository gameStateRepository;

	public static void main(String[] args) {
		SpringApplication.run(BatailleNavaleApplication.class, args);
	}

	@Override
	@Transactional
	public void run(String... args) throws Exception {
//
//		//Users creation and there information, Respect the order here because the order is important:
//		//user hicham:
//		User hicham = new User();
//		hicham.setUsername("Hicham");
//		hicham.setRegistrationDate(java.sql.Date.valueOf(LocalDate.now()));
//		hicham.setUserRank(Rank.or);
//		hicham.setScore(3000.0);
//		userRepository.save(hicham);
//
//		UserInfo hichamInfo = new UserInfo();
//		hichamInfo.setUser(hicham);
//		hichamInfo.setEmail("hicham20359@gmail.com");
//		hichamInfo.setPassword(encoder.encode("hicham"));
//		userInfoRepository.save(hichamInfo);
//
//		//user ghiles:
//		User ghiles = new User();
//		ghiles.setUsername("Ghiles");
//		ghiles.setRegistrationDate(java.sql.Date.valueOf(LocalDate.now()));
//		ghiles.setUserRank(Rank.argent);
//		ghiles.setScore(1000.0);
//		userRepository.save(ghiles);
//
//		UserInfo ghilesInfo = new UserInfo();
//		ghilesInfo.setUser(ghiles);
//		ghilesInfo.setEmail("ghiles@gmail.com");
//		ghilesInfo.setPassword(encoder.encode("ghiles"));
//		userInfoRepository.save(ghilesInfo);
//
//		// Game creation
//		Game game1 = new Game();
//		game1.setDifficulty(Difficulty.difficult);
//		game1.setPlayer_1(hicham);
//		game1.setPlayer_2(ghiles);
//		game1.setStartTime(LocalDateTime.now());
//		game1.setEndTime(LocalDateTime.now().plusHours(1));
//		game1.setWinner(hicham); // hicham is the winner of this game
//		gameRepository.save(game1);
//
//		// UserGame creation :: one for hicham and one for ghiles
//		//JSON Config
////		String configHicham = """
////							{
////								"ships": [
////									{
////										"type": "Carrier",
////										"positions": ["A1", "A2", "A3", "A4", "A5"]
////									},
////									{
////										"type": "Battleship",
////										"positions": ["B1", "B2", "B3", "B4"]
////									},
////									{
////										"type": "Cruiser",
////										"positions": ["C1", "C2", "C3"]
////									},
////									{
////										"type": "Submarine",
////										"positions": ["D1", "D2", "D3"]
////									},
////									{
////										"type": "Destroyer",
////										"positions": ["E1", "E2"]
////									}
////								]
////							}
////							""";
//		Map <String, Integer> configHicham = Map.ofEntries(
//				Map.entry("A1", 1), Map.entry("A2", 1), Map.entry("A3", 1), Map.entry("A4", 1), Map.entry("A5", 1),
//				Map.entry("B1", 2), Map.entry("B2", 2), Map.entry("B3", 2), Map.entry("B4", 2),
//				Map.entry("C1", 3), Map.entry("C2", 3), Map.entry("C3", 3),
//				Map.entry("D1", 4), Map.entry("D2", 4), Map.entry("D3", 4)
//		);
//		UserGameId userGameId1 = new UserGameId(game1.getId(), hicham.getId());
//		UserGame userGame = new UserGame();
//		userGame.setId(userGameId1);
//		userGame.setGame(game1);
//		userGame.setUser(hicham);
//		userGame.setPlayerNumber(1);
//		userGame.setConfig(configHicham);
//		userGameRepository.save(userGame);
//
//		//Configuration for ghiles
////		String configGhiles = """
////								{
////									"ships": [
////										{
////											"type": "Carrier",
////											"positions": ["F1", "F2", "F3", "F4", "F5"]
////										},
////										{
////											"type": "Battleship",
////											"positions": ["G1", "G2", "G3", "G4"]
////										},
////										{
////											"type": "Cruiser",
////											"positions": ["H1", "H2", "H3"]
////										},
////										{
////											"type": "Submarine",
////											"positions": ["I1", "I2", "I3"]
////										},
////										{
////											"type": "Destroyer",
////											"positions": ["J1", "J2"]
////										}
////									]
////								}
////								""";
//		Map<String, Integer> configGhiles = Map.ofEntries(
//				Map.entry("F1", 3),
//				Map.entry("F2", 3),
//				Map.entry("F3", 3),
//				Map.entry("F4", 3),
//				Map.entry("F5", 3),
//				Map.entry("G1", 1),
//				Map.entry("G2", 1),
//				Map.entry("G3", 1),
//				Map.entry("G4", 1),
//				Map.entry("H1", 2),
//				Map.entry("H2", 2),
//				Map.entry("H3", 2),
//				Map.entry("I1", 2),
//				Map.entry("I2", 2),
//				Map.entry("I3", 2),
//				Map.entry("J1", 4),
//				Map.entry("J2", 4)
//		);
//
//		UserGameId userGameId2 = new UserGameId(game1.getId(), ghiles.getId());
//		UserGame userGame2 = new UserGame();
//		userGame2.setId(userGameId2);
//		userGame2.setGame(game1);
//		userGame2.setUser(ghiles);
//		userGame2.setPlayerNumber(2);
//		userGame2.setConfig(configGhiles);
//		userGameRepository.save(userGame2);
//
		Ship ship1Hicham = new Ship();
		ship1Hicham.setSize(ShipType.BATTLESHIP.getSize());
		ship1Hicham.setName(ShipType.BATTLESHIP.toString());
		ship1Hicham.setShipType(ShipType.BATTLESHIP);
		shipRepository.save(ship1Hicham);

		Ship ship3 = new Ship();
		ship3.setSize(ShipType.CARRIER.getSize());
		ship3.setName(ShipType.CARRIER.toString());
		ship3.setShipType(ShipType.CARRIER);
		shipRepository.save(ship3);

		Ship ship4 = new Ship();
		ship4.setSize(ShipType.WARSHIP.getSize());
		ship4.setName(ShipType.WARSHIP.toString());
		ship4.setShipType(ShipType.WARSHIP);
		shipRepository.save(ship4);

		Ship ship5 = new Ship();
		ship5.setSize(ShipType.SUBMARINE.getSize());
		ship5.setName(ShipType.SUBMARINE.toString());
		ship5.setShipType(ShipType.SUBMARINE);
		shipRepository.save(ship5);

		Ship ship2Hicham = new Ship();
		ship2Hicham.setSize(ShipType.CRUISER.getSize());
		ship2Hicham.setName(ShipType.CRUISER.toString());
		ship2Hicham.setShipType(ShipType.CRUISER);
		shipRepository.save(ship2Hicham);


		Ship ship2Ghiles = new Ship();
		ship2Ghiles.setSize(ShipType.DESTROYER.getSize());
		ship2Ghiles.setName(ShipType.DESTROYER.toString());
		ship2Ghiles.setShipType(ShipType.DESTROYER);
		shipRepository.save(ship2Ghiles);
//
//		Move move1Hicham = new Move();
//		move1Hicham.setGame(game1);
//		move1Hicham.setUser(hicham);
//		move1Hicham.setTargetPosition("A1");
//		move1Hicham.setResult(Result.miss);
//		move1Hicham.setMove_time(LocalDateTime.now());
//		moveRepository.save(move1Hicham);
//
//		GameState gameState = new GameState();
//		gameState.setCurrentTurn(ghiles);
//		gameState.setGame(game1);
//		gameState.setRemainingShipsPlayer_2(1);
//		gameState.setRemainingShipsPlayer_1(2);
//		gameState.setStatus(Status.in_progress);
//		gameStateRepository.save(gameState);
//
	}
}
	