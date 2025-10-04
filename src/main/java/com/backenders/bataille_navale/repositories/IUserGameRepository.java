package com.backenders.bataille_navale.repositories;

import com.backenders.bataille_navale.entities.Game;
import com.backenders.bataille_navale.entities.User;
import com.backenders.bataille_navale.entities.UserGame;
import com.backenders.bataille_navale.helpers.UserGameId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IUserGameRepository extends JpaRepository<UserGame, UserGameId> {
    UserGame findUserGameByGameAndUser(Game game, User user);
}
