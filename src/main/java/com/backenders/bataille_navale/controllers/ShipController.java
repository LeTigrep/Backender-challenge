package com.backenders.bataille_navale.controllers;

import com.backenders.bataille_navale.services.IShipService;
import com.backenders.bataille_navale.services.ShipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bataille_navale")
@CrossOrigin(originPatterns = {"http://localhost:3000/"})
public class ShipController {

    private final IShipService shipService;

    public ShipController(IShipService shipService) {
        this.shipService = shipService;
    }

    @GetMapping("/ships")
    public ResponseEntity<?> getAllShips(){
        return shipService.getShips();
    }

    /*
    @PostMapping("/initializeShips")
    public ResponseEntity<?> initializeShips(@RequestBody List<Ship> ships) {
        try {
            List<Ship> initializedShips = shipService.initializeShips(ships);
            return ResponseEntity.ok(initializedShips);
        } catch (InvalidShipPositionException | ShipOverlapException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred: " + e.getMessage());
        }
    }
    @GetMapping("/ships")
    public ResponseEntity<?> getAllShips() {
        try {
            List<Ship> ships = shipService.getAllShips();
            if (ships.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Aucun navire trouvé.");
            }
            return ResponseEntity.ok(ships);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Une erreur inattendue est survenue.");
        }
    }

*/
}
