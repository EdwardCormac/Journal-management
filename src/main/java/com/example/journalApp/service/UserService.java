package com.example.journalApp.service;

import com.example.journalApp.entities.User;
import com.example.journalApp.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class UserService {
    @Autowired
    private UserRepository userRepository;

    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User authenticateAndAuthoriseUser(){
        // No authorisation yet.
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        return findByUserName(userName);
    }

    public void saveUser(User user){
        // Saves/Creates entity
        userRepository.save(user);
    }

    public User saveNewUser(User user){
        try{
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setRoles(List.of("USER"));
            return userRepository.save(user);
        }
        catch (Exception e){
            log.error("Duplicate Entry.");
        }
        return null;
    }

    public User saveNewAdmin(User admin){
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        admin.setRoles(Arrays.asList("USER", "ADMIN"));
        return userRepository.save(admin);
    }

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    public Optional<User> getUserById(ObjectId entryId){
        return userRepository.findById(entryId);
    }

    public void deleteUserById(ObjectId entryId){
        userRepository.deleteById(entryId);
    }

    public User findByUserName(String userName){
        return userRepository.findByUserName(userName);
    }
}

// controller --> service --> repository
