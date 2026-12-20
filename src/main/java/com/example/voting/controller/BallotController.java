package com.example.voting.controller;

import com.example.voting.model.Ballot;
import com.example.voting.service.BallotException;
import com.example.voting.service.BallotService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ballots")
public class BallotController {
    private final BallotService service;

    public BallotController(BallotService service) {
        this.service = service;
    }

    @GetMapping
    public List<Ballot> list() {
        return service.getBallots();
    }

    @PostMapping
    public void create(@RequestHeader("X-Admin-Pin") String pin,
                       @RequestParam String question, @RequestParam String options) {
        service.create(pin, question, options);
    }

    @PutMapping("/{id}")
    public void changeStatus(@RequestHeader("X-Admin-Pin") String pin,
                             @PathVariable int id, @RequestParam boolean open) {
        service.setOpen(pin, id, open);
    }

    @DeleteMapping("/{id}")
    public void delete(@RequestHeader("X-Admin-Pin") String pin, @PathVariable int id) {
        service.delete(pin, id);
    }

    @PostMapping("/{id}/votes")
    public void vote(@PathVariable int id, @RequestParam int choiceId, @RequestParam String studentId) {
        service.vote(id, choiceId, studentId);
    }

    @ExceptionHandler(BallotException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleError(BallotException e) {
        return e.getMessage();
    }
}
