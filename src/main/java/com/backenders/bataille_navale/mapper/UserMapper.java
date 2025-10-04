package com.backenders.bataille_navale.mapper;

import com.backenders.bataille_navale.dto.response.UserDTO;
import com.backenders.bataille_navale.entities.User;

public class UserMapper {
    public static UserDTO toDTO(User user) {
        if(user == null){
            return null;
        }
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .userRank(user.getUserRank())
                .score(user.getScore())
                .bot(user.getBot())
                .build();
    }
}
