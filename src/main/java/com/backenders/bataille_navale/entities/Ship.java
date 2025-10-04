package com.backenders.bataille_navale.entities;

import com.backenders.bataille_navale.enums.ShipType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Ship {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    private ShipType shipType;

    private String name;

    /*// we will not use this attribute
    private int xstart;
    private int ystart;
    private int xend;
    private int yend;
    //*/

    //La taille des navires
    @Column(nullable = false)
    private Integer size;

    //TODO: I think this is not going to be used
//    @Column(name = "is_sunk", nullable = false)
//    private Boolean isSunk = false;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "game_id")
    private Game game;

    //TODO: I think this is not going to be used
//    @Transient  // This field is not saved in the database, it's used for tracking hits
//    private List<int[]> hitPositions = new ArrayList<>();  // Store the hit positions
}
