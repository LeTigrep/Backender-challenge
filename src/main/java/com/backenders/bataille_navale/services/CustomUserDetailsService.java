package com.backenders.bataille_navale.services;

import com.backenders.bataille_navale.entities.User;
import com.backenders.bataille_navale.entities.UserInfo;
import com.backenders.bataille_navale.repositories.IUserInfoRepository;
import com.backenders.bataille_navale.repositories.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final IUserRepository userRepository;
    private final IUserInfoRepository userInfoRepository;

    @Autowired
    public CustomUserDetailsService(IUserRepository userRepository, IUserInfoRepository userInfoRepository) {
        this.userRepository = userRepository;
        this.userInfoRepository = userInfoRepository;
    }
    @Override
    public UserDetails loadUserByUsername(String username){
        Optional<User> user = userRepository.findByUsername(username);
        if(user.isEmpty()){
            throw new UsernameNotFoundException("User does not exist!");
        }
        Optional<UserInfo> userInfo = userInfoRepository.findById(user.get().getId());
        if(userInfo.isEmpty()){
            throw new UsernameNotFoundException("User does not exist!");
        }
        org.springframework.security.core.userdetails.User.UserBuilder builder = org.springframework.security.core.userdetails.User.withUsername(username);
        builder.password(userInfo.get().getPassword());
        return builder.build();
    }
}
