package com.example.journalApp.service;

import com.example.journalApp.entities.JournalEntry;
import com.example.journalApp.entities.User;
import com.example.journalApp.repository.JournalEntryRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class JournalEntryService {
    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private UserService userService;

    @Transactional
    public void saveEntry(JournalEntry journalEntry, String userName){
        // Saves/Creates entity
        try {
            User user = userService.findByUserName(userName);
            journalEntry.setDate(LocalDateTime.now());
            JournalEntry saved = journalEntryRepository.save(journalEntry);
            user.getJournalEntries().add(saved);
            userService.saveUser(user);
        }
        catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException("Atomicity unable to achieve. Please ensure that DB is replicated.");
        }

    }

    public void saveEntry(JournalEntry journalEntry){
        // Saves/Creates entity
        journalEntryRepository.save(journalEntry);
    }

    public List<JournalEntry> getAllEntries(){
        return journalEntryRepository.findAll();
    }

    public Optional<JournalEntry> getEntryById(ObjectId entryId){
        return journalEntryRepository.findById(entryId);
    }

    @Transactional
    public boolean deleteEntryById(ObjectId entryId, String userName){
        boolean removed = false;
        try {
            User user = userService.findByUserName(userName);
            removed = user.getJournalEntries().removeIf(x -> x.getId().equals(entryId));
            if (removed) {
                userService.saveUser(user);
                journalEntryRepository.deleteById(entryId);
            }
        } catch (Exception e){
            System.out.println(e);
            throw new RuntimeException("Error in achieving deletion atomicity. Entry and reference could not be deleted at the same time.");
        }
        return removed;
    }

//    public List<JournalEntry> findByUserName(String username){
//
//    }
}

// controller --> service --> repository
