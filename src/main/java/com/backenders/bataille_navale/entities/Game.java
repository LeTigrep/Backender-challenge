package com.backenders.bataille_navale.entities;

import com.backenders.bataille_navale.dto.response.ShipDTO;
import com.backenders.bataille_navale.enums.Difficulty;
import com.backenders.bataille_navale.enums.Status;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@EqualsAndHashCode(exclude = {"gameState" , "player_1" , "player_2" , "winner" , "gameState" , "moves"} )
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;
    private Status status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @ManyToOne
    @JoinColumn(name = "player_1")
    private User player_1;

    @ManyToOne
    @JoinColumn(name = "player_2")
    private User player_2;

    @ManyToOne
    @JoinColumn(name = "winner_id")
    private User winner;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<Move> moves;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<UserGame> userGames;

    @OneToOne(mappedBy = "game", cascade = CascadeType.ALL)
    private GameState gameState;  // Relation avec GameState

    @Transient
    private List<ShipDTO> Ships;
}
