package com.example.journalApp.controller;

import com.example.journalApp.entities.JournalEntry;
import com.example.journalApp.entities.User;
import com.example.journalApp.service.JournalEntryService;
import com.example.journalApp.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/entry")
public class JournalEntryController {
    // Automatically get the object of journal entry service
    @Autowired
    private JournalEntryService journalEntryService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<?> getAllFromUser(){
        // Remove Auth later by using INTERCEPTOR!
        User userInDb = userService.authenticateAndAuthoriseUser();
        List<JournalEntry> all = userInDb.getJournalEntries();
        if (all != null && !all.isEmpty()){
            return new ResponseEntity<>(all, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PostMapping
    public ResponseEntity<JournalEntry> createEntryForUser(@RequestBody JournalEntry myEntry){
        try {
            // Remove Auth later by using INTERCEPTOR!
            User userInDb = userService.authenticateAndAuthoriseUser();
            // Calls service which acceses DB? Or accesses DB directly.
            journalEntryService.saveEntry(myEntry, userInDb.getUserName());
            return new ResponseEntity<>(myEntry, HttpStatus.CREATED);
        } catch(Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/id/{myId}")
    public ResponseEntity<?> getJournalEntryByIdForUser(@PathVariable ObjectId myId){
        // Remove Auth later by using INTERCEPTOR!
        User userInDb = userService.authenticateAndAuthoriseUser();
        Optional<JournalEntry> journalEntry = journalEntryService.entryInUserList(myId, userInDb);
        if (journalEntry.isPresent()) {
            return new ResponseEntity<>(journalEntry.get(), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/id/{myId}")
    public ResponseEntity<?> deleteJournalEntryByIdForUser(@PathVariable ObjectId myId){
        // Remove Auth later by using INTERCEPTOR!
        User userInDb = userService.authenticateAndAuthoriseUser();
        boolean removed = journalEntryService.deleteEntryById(myId, userInDb.getUserName());
        if (removed){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/id/{myId}")
    public ResponseEntity<?> updateJournalEntryByIdForUser(@PathVariable ObjectId myId, @RequestBody JournalEntry newEntry){
        // Remove Auth later by using INTERCEPTOR!
        User userInDb = userService.authenticateAndAuthoriseUser();
        Optional<JournalEntry> journalEntry = journalEntryService.entryInUserList(myId, userInDb);
        if (journalEntry.isPresent()) {
            JournalEntry oldEntry = journalEntryService.updateOldWithNew(journalEntry.get(), newEntry);
            return new ResponseEntity<>(oldEntry, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
