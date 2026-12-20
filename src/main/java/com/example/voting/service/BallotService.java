package com.example.voting.service;

import com.example.voting.model.Ballot;
import com.example.voting.repository.BallotRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class BallotService {
    private final BallotRepository repository;
    private final String adminPin;

    public BallotService(BallotRepository repository, @Value("${admin.pin}") String adminPin) {
        this.repository = repository;
        this.adminPin = adminPin;
    }

    private void checkPin(String pin) {
        if (!adminPin.equals(pin)) {
            throw new BallotException("Incorrect admin PIN.");
        }
    }

    public List<Ballot> getBallots() {
        return repository.findAll();
    }

    @Transactional
    public void create(String pin, String question, String options) {
        checkPin(pin);
        question = question.strip();
        if (question.isEmpty() || question.length() > 150) {
            throw new BallotException("Enter a question of 1 to 150 characters.");
        }

        List<String> choices = new ArrayList<>();
        for (String line : options.lines().toList()) {
            String label = line.strip();
            if (label.isEmpty()) {
                continue;
            }
            if (label.length() > 60) {
                throw new BallotException("Each choice can have up to 60 characters.");
            }
            for (String previous : choices) {
                if (previous.equalsIgnoreCase(label)) {
                    throw new BallotException("Each choice must be different.");
                }
            }
            choices.add(label);
        }
        if (choices.size() < 2 || choices.size() > 10) {
            throw new BallotException("Enter 2 to 10 choices, one per line.");
        }
        repository.create(question, choices);
    }

    public void setOpen(String pin, int id, boolean open) {
        checkPin(pin);
        if (!repository.setOpen(id, open)) {
            throw new BallotException("Ballot not found.");
        }
    }

    public void delete(String pin, int id) {
        checkPin(pin);
        if (!repository.delete(id)) {
            throw new BallotException("Ballot not found.");
        }
    }

    @Transactional
    public void vote(int id, int choiceId, String studentId) {
        studentId = studentId.strip().toUpperCase(Locale.ROOT);
        if (!studentId.matches("[A-Z0-9-]{1,20}")) {
            throw new BallotException("Use 1 to 20 letters, digits or hyphens for the student ID.");
        }
        Ballot ballot = repository.findById(id)
                .orElseThrow(() -> new BallotException("Ballot not found."));
        if (!ballot.open()) {
            throw new BallotException("Voting has closed.");
        }
        if (!ballot.hasChoice(choiceId)) {
            throw new BallotException("Choose an option from this ballot.");
        }
        try {
            repository.saveVote(id, choiceId, studentId);
        } catch (DuplicateKeyException e) {
            throw new BallotException("This student ID has already voted on this ballot.");
        }
    }
}
