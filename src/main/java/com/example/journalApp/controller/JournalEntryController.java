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
@RequestMapping("/journal")
public class JournalEntryController {
    // Automatically get the object of journal entry service
    @Autowired
    private JournalEntryService journalEntryService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<?> getAllFromUser(){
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
        User userInDb = userService.authenticateAndAuthoriseUser();
        // Is this business logic? I think this should be in service
        List<JournalEntry> collect = userInDb.getJournalEntries()
                .stream()
                .filter(x -> x.getId().equals(myId))
                .toList();
        if (!collect.isEmpty()){
            Optional<JournalEntry> journalEntry = journalEntryService.getEntryById(myId);
            if (journalEntry.isPresent()){
                return new ResponseEntity<>(journalEntry.get(), HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/id/{myId}")
    public ResponseEntity<?> deleteJournalEntryByIdForUser(@PathVariable ObjectId myId){
        // Auth in service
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
        User userInDb = userService.authenticateAndAuthoriseUser();
        // In service?
        List<JournalEntry> collect = userInDb.getJournalEntries()
                .stream()
                .filter(x -> x.getId().equals(myId))
                .toList();
        if (!collect.isEmpty()) {
            Optional<JournalEntry> journalEntry = journalEntryService.getEntryById(myId);
            if (journalEntry.isPresent()) {
                JournalEntry oldEntry = journalEntry.get();
                oldEntry.setTitle(newEntry.getTitle() != null && !newEntry.getTitle().isEmpty() ? newEntry.getTitle() : oldEntry.getTitle());
                oldEntry.setContent(newEntry.getContent() != null && !newEntry.getContent().isEmpty() ? newEntry.getContent() : oldEntry.getContent());
                journalEntryService.saveEntry(oldEntry);
                return new ResponseEntity<>(oldEntry, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
