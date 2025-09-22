package repository.impl;

import model.*;
import repository.SurveyData;
import util.Session;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class MockSurveyData implements SurveyData {

    private final List<Survey> surveys = new ArrayList<>();

    public MockSurveyData() {
        // Beispielhafte Umfrage-Daten
        surveys.add(new Survey("s1", "mike", "Umfrage 1", "Beschreibung 1", "Hagenberg",
                List.of(new DateOption(LocalDate.of(2025, 6, 1), LocalTime.of( 13, 30, 0)),
                        new DateOption(LocalDate.of(2025, 6, 2), LocalTime.of(14, 0, 0)),
                        new DateOption(LocalDate.of(2025, 6, 3), LocalTime.of(15, 0, 0))),
                List.of("mike", "nick", "emma", "ben"), LocalDateTime.of(2025, 5, 29, 12, 0)));
        var s = surveys.get(0);
        s.setVotes(new ArrayList<>(List.of(
                new Participation("mike",
                        new ArrayList<>(List.of(s.getDateOptions().get(0), s.getDateOptions().get(1))),
                        s.getDateOptions().get(0),
                        LocalDateTime.now()),

                new Participation("nick",
                        new ArrayList<>(List.of(s.getDateOptions().get(2))),
                        s.getDateOptions().get(2),
                        LocalDateTime.now()),

                new Participation("emma",
                        new ArrayList<>(List.of(s.getDateOptions().get(1), s.getDateOptions().get(2))),
                        s.getDateOptions().get(1),
                        LocalDateTime.now())
        )));
        // Zweite Beispiel-Umfrage hinzufügen
        surveys.add(new Survey("s2", "lara", "Retrospektive Sprint 5", "Bewertung und Lessons Learned aus dem Sprint", "Linz",
                List.of(
                        new DateOption(LocalDate.of(2025, 6, 5), LocalTime.of(10, 0)),
                        new DateOption(LocalDate.of(2025, 6, 6), LocalTime.of(14, 30)),
                        new DateOption(LocalDate.of(2025, 6, 7), LocalTime.of(9, 0))
                ),
                List.of("lara", "tom", "julia", "leo", "phil", "mike"),
                LocalDateTime.of(2025, 6, 24, 18, 0)));

        var s2 = surveys.get(1);
        s2.setVotes(new ArrayList<>(List.of(
                new Participation("lara",
                        new ArrayList<>(List.of(s2.getDateOptions().get(0), s2.getDateOptions().get(1))),
                        s2.getDateOptions().get(1),
                        LocalDateTime.now()),

                new Participation("tom",
                        new ArrayList<>(List.of(s2.getDateOptions().get(2))),
                        s2.getDateOptions().get(2),
                        LocalDateTime.now()),

                new Participation("julia",
                        new ArrayList<>(List.of(s2.getDateOptions().get(1), s2.getDateOptions().get(2))),
                        s2.getDateOptions().get(1),
                        LocalDateTime.now()),

                new Participation("leo",
                        new ArrayList<>(List.of(s2.getDateOptions().get(0))),
                        s2.getDateOptions().get(0),
                        LocalDateTime.now())
        )));
        surveys.add(new Survey("s3", "phil", "Team-Ausflug Sommer", "Terminfindung für gemeinsamen Ausflug im Juli", "Steyregg",
                List.of(
                        new DateOption(LocalDate.of(2025, 7, 10), LocalTime.of(9, 0)),
                        new DateOption(LocalDate.of(2025, 7, 11), LocalTime.of(10, 0)),
                        new DateOption(LocalDate.of(2025, 7, 12), LocalTime.of(11, 0))
                ),
                List.of("phil", "nina", "tobi", "sara", "emma"),
                LocalDateTime.of(2025, 7, 5, 23, 59)));

        var s3 = surveys.get(2);

        s3.setVotes(new ArrayList<>(List.of(
                new Participation("phil",
                        new ArrayList<>(List.of(s3.getDateOptions().get(0), s3.getDateOptions().get(1))),
                        s3.getDateOptions().get(1),
                        LocalDateTime.now()),

                new Participation("nina",
                        new ArrayList<>(List.of(s3.getDateOptions().get(1), s3.getDateOptions().get(2))),
                        s3.getDateOptions().get(2),
                        LocalDateTime.now()),

                new Participation("tobi",
                        new ArrayList<>(List.of(s3.getDateOptions().get(0))),
                        s3.getDateOptions().get(0),
                        LocalDateTime.now()),

                new Participation("emma",
                        new ArrayList<>(List.of(s3.getDateOptions().get(2))),
                        s3.getDateOptions().get(2),
                        LocalDateTime.now())
        )));
        surveys.add(new Survey("s4", "lara", "Feedback-Runde Q2", "Kurze Feedback-Session zum abgelaufenen Quartal", "Wels",
                List.of(
                        new DateOption(LocalDate.of(2025, 7, 3), LocalTime.of(14, 0)),
                        new DateOption(LocalDate.of(2025, 7, 4), LocalTime.of(15, 0))
                ),
                List.of("lara", "mike", "lisa", "ben"),
                LocalDateTime.of(2025, 7, 1, 23, 59)));

        var s4 = surveys.get(3);
        s4.setVotes(new ArrayList<>(List.of(
                new Participation("lara",
                        new ArrayList<>(List.of(s4.getDateOptions().get(0), s4.getDateOptions().get(1))),
                        s4.getDateOptions().get(1),
                        LocalDateTime.now()),

                new Participation("mike",
                        new ArrayList<>(List.of(s4.getDateOptions().get(0))),
                        s4.getDateOptions().get(0),
                        LocalDateTime.now()),

                new Participation("ben",
                        new ArrayList<>(List.of(s4.getDateOptions().get(1))),
                        s4.getDateOptions().get(1),
                        LocalDateTime.now())
        )));

        surveys.add(new Survey("s5", "mike", "Planung Sommerfest", "Terminfindung für das Team-Sommerfest", "Wien",
                List.of(
                        new DateOption(LocalDate.of(2025, 7, 15), LocalTime.of(16, 0)),
                        new DateOption(LocalDate.of(2025, 7, 16), LocalTime.of(17, 0))
                ),
                List.of("mike", "nina", "tobi", "emma"),
                LocalDateTime.of(2025, 7, 10, 12, 0)));

        var s5 = surveys.get(4);
        s5.setVotes(new ArrayList<>(List.of(
                new Participation("mike",
                        new ArrayList<>(List.of(s5.getDateOptions().get(0))),
                        s5.getDateOptions().get(0),
                        LocalDateTime.now()),

                new Participation("nina",
                        new ArrayList<>(List.of(s5.getDateOptions().get(0), s5.getDateOptions().get(1))),
                        s5.getDateOptions().get(1),
                        LocalDateTime.now()),

                new Participation("emma",
                        new ArrayList<>(List.of(s5.getDateOptions().get(1))),
                        s5.getDateOptions().get(1),
                        LocalDateTime.now())
        )));
        surveys.add( new Survey(
                "s103",
                "mike",
                "Brainstorming für Sommerprojekt",
                "Ideensammlung für das nächste Sommerprojekt", "Traun",
                List.of(
                        new DateOption(LocalDate.of(2025, 7, 5), LocalTime.of(10, 0)),
                        new DateOption(LocalDate.of(2025, 7, 6), LocalTime.of(14, 30)),
                        new DateOption(LocalDate.of(2025, 7, 7), LocalTime.of(16, 0))
                ),
                List.of("lara", "julia", "leo", "mike"),
                LocalDateTime.of(2025, 7, 3, 18, 0)
        ));
        var s6 = surveys.get(5);
        s6.setVotes(new ArrayList<>(List.of(
                new Participation("lara",
                        new ArrayList<>(List.of(s6.getDateOptions().get(0))),
                        s6.getDateOptions().get(0),
                        LocalDateTime.now()),

                new Participation("julia",
                        new ArrayList<>(List.of(s6.getDateOptions().get(1))),
                        s6.getDateOptions().get(1),
                        LocalDateTime.now())
        )));
        surveys.add(new Survey(
                "s104",
                "anna",
                "Workshop Terminfindung",
                "Wann findet der Workshop statt?", "Wels",
                List.of(
                        new DateOption(LocalDate.of(2025, 8, 10), LocalTime.of(9, 0)),
                        new DateOption(LocalDate.of(2025, 8, 11), LocalTime.of(15, 0)),
                        new DateOption(LocalDate.of(2025, 8, 12), LocalTime.of(13, 30))
                ),
                List.of(("mike"), ("anna"), "phil", "lisa"),
                LocalDateTime.of(2025, 8, 8, 12, 0)
        ));
        var surveyMikeParticipant = surveys.get(6);
        surveyMikeParticipant.setVotes(new ArrayList<>(List.of(
                new Participation("mike", List.of(surveyMikeParticipant.getDateOptions().get(1), surveyMikeParticipant.getDateOptions().get(2)), surveyMikeParticipant.getDateOptions().get(2), LocalDateTime.now()),
                new Participation("phil", List.of(surveyMikeParticipant.getDateOptions().get(0)), surveyMikeParticipant.getDateOptions().get(0), LocalDateTime.now())
        )));

        surveys.add( new Survey(
                "s999",
                "phil",
                "Zu Spät abgestimmt",
                "War das schon?", "Traun",
                List.of(
                        new DateOption(LocalDate.of(2025, 3, 10), LocalTime.of(9, 0)),
                        new DateOption(LocalDate.of(2025, 4, 11), LocalTime.of(15, 0)),
                        new DateOption(LocalDate.of(2025, 3, 12), LocalTime.of(13, 30))
                ),
                List.of("mike", "anna", "phil", "lisa"),
                LocalDateTime.of(2025, 3, 8, 12, 0)
        ));
        var finishedByClosingDate = surveys.get(7);

        finishedByClosingDate.setVotes(new ArrayList<>(List.of(
                new Participation(
                        "mike",
                        new ArrayList<>(List.of(
                                finishedByClosingDate.getDateOptions().get(1),
                                finishedByClosingDate.getDateOptions().get(2)
                        )),
                        finishedByClosingDate.getDateOptions().get(2),
                        LocalDateTime.now()
                )
        )));

    }


    @Override
    public List<Survey> getAllSurveys(String username) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        return surveys.stream().filter(survey ->
                survey.getOwnerUsername().equals(username) ||
                        survey.getParticipants().stream()
                                .anyMatch(participant -> participant.getUsername().equals(username))).toList();

    }

    @Override
    public List<Survey> getOwnSurveys(String username) throws InterruptedException {
        Thread.sleep(1000); // Simulierte Verzögerung
        return surveys.stream()
                .filter(survey -> survey.getOwnerUsername().equals(username))
                .toList();
    }

    @Override
    public List<Survey> getOpenSurveys(String username) throws InterruptedException {
        Thread.sleep(1000);
        return surveys.stream()
                .filter(survey -> survey.getStatus() == Survey.SurveyStatus.OPEN)
                .toList();
    }

    @Override
    public List<Survey> getFinishedSurveys(String username) throws InterruptedException {
        Thread.sleep(1000);
        return surveys.stream()
                .filter(survey -> survey.getStatus() == Survey.SurveyStatus.FINISHED || survey.getClosingDateTime().isBefore(LocalDateTime.now())
                || survey.getStatus() == Survey.SurveyStatus.CLOSED_BY_CREATOR)
                .toList();
    }

    @Override
    public List<Survey> getSurveysById(List<String> surveyIds) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        if (surveyIds == null || surveyIds.isEmpty()) {
            throw new IllegalArgumentException("Survey IDs cannot be null or empty");
        }
        List<Survey> result = new ArrayList<>();
        for (String id : surveyIds) {
            Survey survey = getSurveyById(id);
            result.add(survey);
        }
        return result;
    }


    @Override
    public Survey getSurveyById(String surveyId) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        return surveys.stream()
                .filter(survey -> survey.getSurveyId().equals(surveyId))
                .findFirst()
                .orElseThrow(() -> new Exception("Survey not found"));
    }

    @Override
    public void createSurvey(Survey survey) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        if (survey == null || survey.getSurveyId() == null || survey.getOwnerUsername() == null) {
            throw new IllegalArgumentException("Survey and its required fields cannot be null");
        }
        if (surveys.stream().anyMatch(s -> s.getSurveyId().equals(survey.getSurveyId()))) {
            throw new Exception("Survey with this ID already exists");
        }
        surveys.add(survey);
    }

    @Override
    public void updateSurvey(Survey survey) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        if (survey == null || survey.getSurveyId() == null) {
            throw new IllegalArgumentException("Survey and its ID cannot be null");
        }
        Survey existingSurvey = getSurveyById(survey.getSurveyId());
        if (existingSurvey == null) {
            throw new Exception("Survey not found");
        }
        // Aktualisiere die Felder des bestehenden Surveys
        existingSurvey.setTitle(survey.getTitle());
        existingSurvey.setDescription(survey.getDescription());
        existingSurvey.setDateOptions(survey.getDateOptions());
        existingSurvey.setParticipants(survey.getParticipants());
        existingSurvey.setClosingDateTime(survey.getClosingDateTime());
        existingSurvey.setStatus(survey.getStatus());

    }

    @Override
    public void addDateOption(String surveyId, DateOption option) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        if (surveyId == null || option == null) {
            throw new IllegalArgumentException("Survey ID and DateOption cannot be null");
        }
        Survey survey = getSurveyById(surveyId);
        if (survey.getDateOptions().contains(option)) {
            throw new Exception("DateOption already exists in this survey");
        }
        survey.getDateOptions().add(option);
    }

    @Override
    public void removeDateOption(String surveyId, DateOption option) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        if (surveyId == null || option == null) {
            throw new IllegalArgumentException("Survey ID and DateOption cannot be null");
        }
        Survey survey = getSurveyById(surveyId);
        if (!survey.getDateOptions().contains(option)) {
            throw new Exception("DateOption does not exist in this survey");
        }
        survey.getDateOptions().remove(option);
    }

    @Override
    public void setParticipation(String surveyId, Participation newVote) throws Exception {
        Survey survey = getSurveyById(surveyId);
        List<Participation> votes = survey.getVotes();

        if (votes == null) {
            votes = new ArrayList<>();
            survey.setVotes(votes);
        }

        // Suche bestehende Participation
        for (Participation p : votes) {
            if (p.getUsername().equals(newVote.getUsername())) {
                // Update bestehender Participation
                p.setSelectedOptions(newVote.getSelectedOptions());
                p.setPreferredOption(newVote.getPreferredOption());
                return;
            }
        }

        // Falls keine vorhanden: neue hinzufügen
        votes.add(newVote);
    }

    @Override
    public void removeParticipation(String surveyId, Participation participation) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        if (surveyId == null || participation == null) {
            throw new IllegalArgumentException("Survey ID and Participation cannot be null");
        }
        Survey survey = getSurveyById(surveyId);
        if (!survey.getVotes().remove(participation)) {
            throw new Exception("Participation does not exist in this survey");
        }

    }

    @Override
    public void addParticipant(String surveyId, User user) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        if (surveyId == null || user == null) {
            throw new IllegalArgumentException("Survey ID and User cannot be null");
        }
        Survey survey = getSurveyById(surveyId);
        if (survey.getParticipants().stream()
                .anyMatch(participant -> participant.getUsername().equals(user.getUsername()))) {
            throw new Exception("User already exists in this survey");
        }
        survey.getParticipants().add(new Membership(user.getUsername()));
    }

    @Override
    public void removeParticipant(String surveyId, User user) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        if (surveyId == null || user == null) {
            throw new IllegalArgumentException("Survey ID and User cannot be null");
        }
        Survey survey = getSurveyById(surveyId);
        Membership membershipToRemove = survey.getParticipants().stream()
                .filter(participant -> participant.getUsername().equals(user.getUsername()))
                .findFirst()
                .orElseThrow(() -> new Exception("User not found in this survey"));
        survey.getParticipants().remove(membershipToRemove);
    }

    @Override
    public void updateSurveyStatus(String surveyId, Survey.SurveyStatus status) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        if (surveyId == null || status == null) {
            throw new IllegalArgumentException("Survey ID and Status cannot be null");
        }
        Survey survey = getSurveyById(surveyId);
        survey.setStatus(status);
    }

    @Override
    public void deleteSurvey(String surveyId) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        if (surveyId == null) {
            throw new IllegalArgumentException("Survey ID cannot be null");
        }
        Survey existingSurvey = getSurveyById(surveyId);
        surveys.remove(existingSurvey);
    }

    @Override
    public void joinSurveyById(String surveyId, String username) throws Exception {
        Thread.sleep(1000); // Simulierte Verzögerung
        if (surveyId == null || username == null) {
            throw new IllegalArgumentException("Survey ID and User cannot be null");
        }
        Survey survey = getSurveyById(surveyId);
        // Überprüfen, ob der Benutzer bereits teilgenommen hat
        List<Membership> participants = survey.getParticipants();
        for (Membership participant : participants) {
            if (participant.getUsername().equals(username)) {
                if (participant.hasJoined()) {
                    throw new Exception("User already joined this survey");
                } else {
                    participant.setJoined(); // Markiere als beigetreten
                    return;
                }
            }
        }

        // Wenn der Benutzer nicht in der Teilnehmerliste ist, darf er nicht beitreten
        throw new Exception("User is not a participant of this survey");
    }


}