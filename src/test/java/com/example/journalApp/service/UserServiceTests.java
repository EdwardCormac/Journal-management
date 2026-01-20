package com.example.journalApp.service;

import com.example.journalApp.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class UserServiceTests {
    @Autowired
    private UserRepository userRepository;

    @ParameterizedTest
    @CsvSource({
            "TheDoctor", "Aether", "Heavenly Principles", "Istaroth", "Asmoday", "Nebarius", "Ronova"
    })
    public void testFindByUserName(String name){
        assertNotNull(userRepository.findByUserName(name), "Failed for" + name);
    }
}
