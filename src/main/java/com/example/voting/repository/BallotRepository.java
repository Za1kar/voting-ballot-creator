package com.example.voting.repository;

import com.example.voting.model.Ballot;
import java.util.List;
import java.util.Optional;

public interface BallotRepository {
    List<Ballot> findAll();
    Optional<Ballot> findById(int id);
    void create(String question, List<String> choices);
    boolean setOpen(int id, boolean open);
    boolean delete(int id);
    void saveVote(int ballotId, int choiceId, String studentId);
}
