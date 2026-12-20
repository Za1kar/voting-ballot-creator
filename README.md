# Voting Ballot Creator

A small Spring Boot application for class votes. An admin creates a question with
2 to 10 choices. Each student can select one choice per ballot. The admin can
check vote counts, close or reopen voting, and delete a ballot.

[GitHub repository](https://github.com/Za1kar/voting-ballot-creator)

## Run locally

Use JDK 17 or newer and Maven 3.9+. From the folder containing `pom.xml`, run:

```sh
mvn spring-boot:run
```

Alternatively, open the Maven project in IntelliJ IDEA and run `VotingApplication`.
H2 creates its database in `./data` on first start. No separate database server is needed.

## Try it

1. Open [Admin](http://127.0.0.1:8080/admin.html) and enter the demo PIN `1234`.
2. Enter **Which day works best?** and type **Monday** and **Friday** on separate lines. Click **Create ballot**.
3. Open [Vote](http://127.0.0.1:8080/), enter `S101`, select Monday and submit. Try voting again with the same ID.
4. Return to Admin. Check the count and click **Close voting**. The Vote page now shows the results. Refresh if using two tabs.

This is a local classroom demo. The PIN protects changes and can be set with the
`ADMIN_PIN` environment variable. Counts are public through the API. Student IDs
are self-entered and stored with each vote. Use example IDs.

## Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/` | Voter page |
| GET | `/admin.html` | Admin page |
| GET | `/api/ballots` | List ballots, choices and counts |
| POST | `/api/ballots` | Create a ballot with `question` and newline-separated `options` |
| PUT | `/api/ballots/{id}` | Set `open` to true or false |
| DELETE | `/api/ballots/{id}` | Delete a ballot and its choices and votes |
| POST | `/api/ballots/{id}/votes` | Submit `studentId` and `choiceId` |

Requests use form parameters. Create, update and delete require the `X-Admin-Pin` header.

## How it works

- `BallotController` receives HTTP requests and returns validation messages.
- `BallotService` checks the PIN, choices and voting rules.
- `BallotRepository` defines the database operations. `JdbcBallotRepository` implements them with Spring JDBC.
- `Ballot` and `Choice` are Java records. One ballot has many choices (1:N).
  Students and ballots have a many-to-many relationship through `votes` (N:M).
  The primary key on student ID and ballot ID prevents duplicate votes.

Database settings and table definitions are in `src/main/resources/application.properties`
and `src/main/resources/schema.sql`.
