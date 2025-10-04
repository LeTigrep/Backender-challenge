package com.backenders.bataille_navale.entities;

import com.backenders.bataille_navale.enums.Rank;
import com.backenders.bataille_navale.enums.Status;
import com.backenders.bataille_navale.enums.UserStats;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Date;
import java.util.Objects;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Entity
@Getter
@Setter
@EqualsAndHashCode(exclude = { "userInfo", "userGames", "moves", "gameState" })
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String username;
    private Date registrationDate;

    @Enumerated(EnumType.STRING)
    private Rank userRank;

    private Double score;

    private Boolean bot=false; //true is a bot

    private UserStats userStatus= UserStats.completed;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonManagedReference
    private UserInfo userInfo;

//    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @OneToMany(fetch = FetchType.EAGER, mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<UserGame> userGames;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<Move> moves;

    @OneToOne(mappedBy = "currentTurn", cascade = CascadeType.ALL)
    private GameState gameState;

}

