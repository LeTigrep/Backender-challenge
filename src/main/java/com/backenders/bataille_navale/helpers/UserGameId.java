package com.backenders.bataille_navale.helpers;


import jakarta.persistence.Embeddable;
import lombok.Data;

import java.io.Serializable;
import java.util.Objects;

// Composite primary key class
@Data
@Embeddable
public class UserGameId implements Serializable {

    private Integer gameId;
    private Integer userId;

    // Default constructor
    public UserGameId() {}

    public UserGameId(Integer gameId, Integer userId) {
        this.gameId = gameId;
        this.userId = userId;
    }

    // equals and hashCode implementation
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserGameId that = (UserGameId) o;
        return Objects.equals(gameId, that.gameId) && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(gameId, userId);
    }
}

