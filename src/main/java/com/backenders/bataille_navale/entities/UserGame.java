package com.backenders.bataille_navale.entities;

import com.backenders.bataille_navale.helpers.IntegerIntegerMapConverter;
import com.backenders.bataille_navale.helpers.StringIntegerMapConverter;
import com.backenders.bataille_navale.helpers.UserGameId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Map;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(exclude = { "game", "user"})
public class UserGame {

    @EmbeddedId
    private UserGameId id;

    @ManyToOne
    @MapsId("gameId")  // This refers to the gameId in UserGameId
    @JoinColumn(name = "game_id")
    private Game game;

    @ManyToOne
    @MapsId("userId")  // This refers to the userId in UserGameId
    @JoinColumn(name = "user_id")
    private User user;

    //Nombre de joueur dans un game
    private Integer playerNumber;

    //La configuration du board game
    @Column(columnDefinition = "json")
    @Convert(converter = StringIntegerMapConverter.class)
    private Map<String, Integer> config;

    //remaining cells per ship
    //uses jsonConverter in helper to convert from map to string for DB
    @Column(columnDefinition = "json")
    @Convert(converter = IntegerIntegerMapConverter.class)
    private Map<Integer, Integer> remainingCellsPerShip;
}
