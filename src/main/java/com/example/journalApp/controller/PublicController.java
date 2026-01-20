package com.example.journalApp.controller;

import com.example.journalApp.entities.User;
import com.example.journalApp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/public")
public class PublicController {
    @Autowired
    UserService userService;

    @GetMapping
    public String healthCheck() {
        return "Health Checking";
    }

    @PostMapping("/create-user")
    public User createUser(@RequestBody User user){
        return userService.saveNewUser(user);
    }
}
