package com.example.voting.model;

import java.util.List;

public record Ballot(int id, String question, boolean open, List<Choice> choices) {
    public Ballot {
        choices = List.copyOf(choices);
    }

    public boolean hasChoice(int choiceId) {
        for (Choice choice : choices) {
            if (choice.id() == choiceId) {
                return true;
            }
        }
        return false;
    }
}
