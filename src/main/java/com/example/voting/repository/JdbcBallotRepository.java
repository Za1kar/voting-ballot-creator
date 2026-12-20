package com.example.voting.repository;

import com.example.voting.model.Ballot;
import com.example.voting.model.Choice;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcBallotRepository implements BallotRepository {
    private final JdbcTemplate jdbc;

    public JdbcBallotRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private List<Choice> findChoices(int ballotId) {
        String sql = """
                SELECT c.id, c.label, COUNT(v.student_id) AS total
                FROM choices c LEFT JOIN votes v ON c.id = v.choice_id
                WHERE c.ballot_id = ?
                GROUP BY c.id, c.label ORDER BY c.id
                """;
        return jdbc.query(sql, (rs, row) ->
                new Choice(rs.getInt("id"), rs.getString("label"), rs.getInt("total")), ballotId);
    }

    @Override
    public List<Ballot> findAll() {
        return jdbc.query("SELECT * FROM ballots ORDER BY id DESC", (rs, row) ->
                new Ballot(rs.getInt("id"), rs.getString("question"),
                        rs.getBoolean("is_open"), findChoices(rs.getInt("id"))));
    }

    @Override
    public Optional<Ballot> findById(int id) {
        // Keep the ballot open until the current vote is saved.
        return jdbc.query("SELECT * FROM ballots WHERE id = ? FOR UPDATE", (rs, row) ->
                new Ballot(id, rs.getString("question"), rs.getBoolean("is_open"),
                        findChoices(id)), id).stream().findFirst();
    }

    @Override
    public void create(String question, List<String> choices) {
        SimpleJdbcInsert insert = new SimpleJdbcInsert(jdbc)
                .withTableName("ballots").usingColumns("question").usingGeneratedKeyColumns("id");
        int id = insert.executeAndReturnKey(Map.of("question", question)).intValue();
        for (String label : choices) {
            jdbc.update("INSERT INTO choices (ballot_id, label) VALUES (?, ?)", id, label);
        }
    }

    @Override
    public boolean setOpen(int id, boolean open) {
        return jdbc.update("UPDATE ballots SET is_open = ? WHERE id = ?", open, id) == 1;
    }

    @Override
    public boolean delete(int id) {
        return jdbc.update("DELETE FROM ballots WHERE id = ?", id) == 1;
    }

    @Override
    public void saveVote(int ballotId, int choiceId, String studentId) {
        jdbc.update("MERGE INTO voters (student_id) KEY(student_id) VALUES (?)", studentId);
        jdbc.update("INSERT INTO votes (student_id, ballot_id, choice_id) VALUES (?, ?, ?)",
                studentId, ballotId, choiceId);
    }
}
