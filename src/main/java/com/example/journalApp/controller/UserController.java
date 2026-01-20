package com.example.journalApp.controller;

import com.example.journalApp.entities.User;
import com.example.journalApp.repository.UserRepository;
import com.example.journalApp.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    // CRUD operations
    @Autowired
    UserService userService;
    @Autowired
    private UserRepository userRepository;

    @PutMapping
    public ResponseEntity<?> updateUser(@RequestBody User user){
        // Remove Auth later by using INTERCEPTOR!
        User userInDb = userService.authenticateAndAuthoriseUser();
        User updated = null;
        // Part of service?
        if (userInDb != null){
            userInDb.setUserName(user.getUserName());
            userInDb.setPassword(user.getPassword());
            updated = userService.saveNewUser(userInDb);
        }
        return new ResponseEntity<>(updated, HttpStatus.NO_CONTENT);
    }

    @DeleteMapping
    public ResponseEntity<?> deleteUser(){
        // Remove Auth later by using INTERCEPTOR!
        User userInDb = userService.authenticateAndAuthoriseUser();
        userRepository.deleteByUserName(userInDb.getUserName());
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
