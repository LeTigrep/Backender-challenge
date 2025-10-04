package com.backenders.bataille_navale.services;

import com.backenders.bataille_navale.dto.response.ShipDTO;
import com.backenders.bataille_navale.entities.Ship;
import com.backenders.bataille_navale.enums.Difficulty;
import com.backenders.bataille_navale.mapper.ShipMapper;
import com.backenders.bataille_navale.repositories.IShipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ShipService implements IShipService {
    private final IShipRepository shipRepository;
    private final GameStateService gameStateService;
    @Autowired
    public ShipService(IShipRepository shipRepository, GameStateService gameStateService) {
        this.shipRepository = shipRepository;
        this.gameStateService = gameStateService;
    }

    @Override
    public ResponseEntity<List<ShipDTO>> getShips() {
        List<Ship> allShips = shipRepository.findAll();
        List<ShipDTO> ships = allShips.stream().map(ShipMapper::toDTO).collect(Collectors.toList());
        return new ResponseEntity<>(ships, HttpStatus.OK);
    }

    @Override
    public List<ShipDTO> getShipsPerDifficulty(Difficulty difficulty) {
        // Determine the number of ships to retrieve based on difficulty
        Integer numberOfShips = gameStateService.initialShips(difficulty);
        List<Ship> allShips = shipRepository.findAll();
        if (allShips.size() < numberOfShips) {
            return allShips.stream()
                    .map(ShipMapper::toDTO)
                    .collect(Collectors.toList());
        }
        Collections.shuffle(allShips);
        return allShips.subList(0, numberOfShips).stream()
                .map(ShipMapper::toDTO)
                .collect(Collectors.toList());
    }

    /*
        @Transactional
        public List<Ship> initializeShips(List<Ship> ships) throws InvalidShipPositionException, ShipOverlapException {
            validatePositions(ships);
            return shipRepository.saveAll(ships);
        }

        public List<Ship> getAllShips() {
            return shipRepository.findAll();
        }

        public void validatePositions(List<Ship> ships) throws InvalidShipPositionException, ShipOverlapException {
            List<int[]> occupiedPositions = new ArrayList<>();

            for (Ship ship : ships) {
                // Vérifier si un navire avec le même nom, le même user ID, et le même game ID existe déjà dans la base de données
                if (shipRepository.existsByNameAndUserIdAndGameId(ship.getName(), ship.getUser().getId(), ship.getGame().getId())) {
                    throw new InvalidShipPositionException("Le navire '" + ship.getName() + "'   existe déjà pour cet utilisateur dans ce jeu.");
                }

                // Vérifier que les navires ne sortent pas de la grille
                if (!isInsideGrid(ship.getXstart(), ship.getYstart()) || !isInsideGrid(ship.getXend(), ship.getYend())) {
                    throw new InvalidShipPositionException("Le navire '" + ship.getShipType() + "' est en dehors de la grille.");
                }

                // Vérifier la direction des navires
                if (!isHorizontalOrVertical(ship.getXstart(), ship.getYstart(), ship.getXend(), ship.getYend())) {
                    throw new InvalidShipPositionException("Le navire '" + ship.getShipType() + "' doit être placé horizontalement ou verticalement.");
                }

                // Vérifier que les navires ne se chevauchent pas
                List<int[]> shipPositions = getShipPositions(ship.getXstart(), ship.getYstart(), ship.getXend(), ship.getYend());

                for (int[] position : shipPositions) {
                    if (isPositionOccupied(position, occupiedPositions)) {
                        throw new ShipOverlapException("Le navire '" + ship.getShipType() + "' se chevauche avec un autre navire.");
                    }
                }
                occupiedPositions.addAll(shipPositions);
            }
        }

        private List<int[]> getShipPositions(int xStart, int yStart, int xEnd, int yEnd) {
            List<int[]> positions = new ArrayList<>();
            if (xStart == xEnd) {
                for (int y = Math.min(yStart, yEnd); y <= Math.max(yStart, yEnd); y++) {
                    positions.add(new int[]{xStart, y});
                }
            } else if (yStart == yEnd) {
                for (int x = Math.min(xStart, xEnd); x <= Math.max(xStart, xEnd); x++) {
                    positions.add(new int[]{x, yStart});
                }
            }
            return positions;
        }

        private boolean isPositionOccupied(int[] position, List<int[]> occupiedPositions) {
            for (int[] occupied : occupiedPositions) {
                if (occupied[0] == position[0] && occupied[1] == position[1]) {
                    return true;
                }
            }
            return false;
        }

        private boolean isHorizontalOrVertical(int xStart, int yStart, int xEnd, int yEnd) {
            return xStart == xEnd || yStart == yEnd;
        }

        private boolean isInsideGrid(int x, int y) {
            return x >= 1 && x <= 10 && y >= 1 && y <= 10;
        }
    */

}
