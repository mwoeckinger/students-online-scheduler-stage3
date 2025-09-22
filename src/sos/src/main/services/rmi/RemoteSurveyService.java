package services.rmi;

import model.Membership;
import model.Participation;
import model.Survey;
import repository.SurveyData;
import services.NotificationService;
import services.SurveyService;
import services.UserService;
import util.ServiceFactory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Objects;

public class RemoteSurveyService extends UnicastRemoteObject implements SurveyService {

    private final SurveyData repo;
    private final NotificationService mailService;
    private final UserService userService;

    public RemoteSurveyService(SurveyData repo, NotificationService mailService, UserService userService) throws RemoteException {
        super(0);
        this.repo = repo;
        this.mailService = mailService;
        this.userService = userService;
    }

    // ===================== Umfragen laden =====================

    @Override
    public List<Survey> getOwnSurveys(String username) throws RemoteException {
        try {
            if (username == null || username.isEmpty()) {
                throw new IllegalArgumentException("Username cannot be null or empty");
            }
            return repo.getOwnSurveys(username).stream()
                    .filter(survey -> {
                        try {
                            return isSurveyOwner(username, survey);
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .toList();
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Laden eigener Umfragen", e);
        }
    }

    @Override
    public List<Survey> getOpenSurveys(String username) throws RemoteException {
        try {
            if (username == null || username.isEmpty()) {
                throw new IllegalArgumentException("Username cannot be null or empty");
            }
            return repo.getOpenSurveys(username).stream()
                    .filter(survey -> {
                        try {
                            return isSurveyOwner(username, survey) || hasJoined(username, survey);
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .toList();
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Laden offener Umfragen", e);
        }
    }

    @Override
    public List<Survey> getFinishedSurveys(String username) throws RemoteException {
        try {
            if (username == null || username.isEmpty()) {
                throw new IllegalArgumentException("Username cannot be null or empty");
            }
            return repo.getFinishedSurveys(username).stream()
                    .filter(survey -> {
                        try {
                            return isSurveyOwner(username, survey) || hasJoined(username, survey);
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .toList();
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Laden abgeschlossener Umfragen", e);
        }
    }

    @Override
    public List<Survey> getAllSurveys(String username) throws RemoteException {
        try {
            if (username == null || username.isEmpty()) {
                throw new IllegalArgumentException("Username cannot be null or empty");
            }
            return repo.getAllSurveys(username).stream()
                    .filter(survey -> {
                        try {
                            return isSurveyOwner(username, survey) || hasJoined(username, survey);
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .toList();
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Laden aller Umfragen", e);
        }
    }

    @Override
    public Survey getSurveyById(String surveyId) throws RemoteException {
        try {
            if (surveyId == null || surveyId.isEmpty()) {
                throw new IllegalArgumentException("Survey ID cannot be null or empty");
            }
            return repo.getSurveyById(surveyId);
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Laden der Umfrage", e);
        }
    }

    // ===================== Erstellung & Änderungen =====================

    @Override
    public void createSurvey(Survey newSurvey) throws RemoteException {
        try {
            if (newSurvey == null || newSurvey.getTitle() == null || newSurvey.getDescription() == null) {
                throw new IllegalArgumentException("Survey or required fields cannot be null");
            }
            repo.createSurvey(newSurvey);
            for (Membership participant : newSurvey.getParticipants()) {
                if (Objects.equals(participant.getUsername(), newSurvey.getOwnerUsername())) continue;
                mailService.sendSurveyInvite(userService.getEmail(participant.getUsername()),
                        newSurvey.getSurveyId(),
                        newSurvey.getTitle(), newSurvey.getClosingDateTime().toString());
            }
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Erstellen der Umfrage", e);
        }
    }

    @Override
    public void setParticipation(String surveyId, Participation vote) throws RemoteException {
        try {
            if (vote == null || vote.getUsername() == null || vote.getSelectedOptions() == null) {
                throw new IllegalArgumentException("Participation or required fields cannot be null");
            }
            repo.setParticipation(surveyId, vote);
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Setzen der Teilnahme", e);
        }
    }

    @Override
    public void deleteSurvey(String surveyId) throws RemoteException {
        try {
            repo.deleteSurvey(surveyId);
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Löschen der Umfrage", e);
        }
    }

    @Override
    public void joinSurveyById(String surveyId, String username) throws RemoteException {
        try {
            repo.joinSurveyById(surveyId, username);
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Beitreten zur Umfrage", e);
        }
    }

    @Override
    public void updateSurvey(Survey survey) throws RemoteException {
        try {
            if (survey == null || survey.getSurveyId() == null) {
                throw new IllegalArgumentException("Survey or survey ID cannot be null");
            }

            Survey existingSurvey = repo.getSurveyById(survey.getSurveyId());
            if (existingSurvey == null) {
                throw new IllegalArgumentException("Survey with ID " + survey.getSurveyId() + " does not exist");
            }

            List<String> validUsernames = survey.getParticipants().stream()
                    .map(Membership::getUsername)
                    .toList();

            List<Participation> filteredVotes = survey.getVotes().stream()
                    .filter(p -> validUsernames.contains(p.getUsername()))
                    .toList();

            survey.setVotes(filteredVotes);
            if ((survey.getStatus() == Survey.SurveyStatus.FINISHED || survey.getStatus() == Survey.SurveyStatus.CLOSED_BY_CREATOR) &&
            (survey.getPreviousStatus() == Survey.SurveyStatus.OPEN)) {
                // Abschlussmails an alle Teilnehmer senden
                for (Membership participant : survey.getParticipants()) {
                    String email = userService.getEmail(participant.getUsername());
                    if (email != null) {
                        mailService.sendSurveyClosure(email, survey.getSurveyId(), survey.getTitle(), survey.getPreferredDateFormatted());
                    }
                }
            }
                    repo.updateSurvey(survey);
        } catch (Exception e) {
            throw new RemoteException("Fehler beim Aktualisieren der Umfrage", e);
        }
    }

    // ===================== Prüfmethoden =====================

    @Override
    public boolean hasJoined(String username, Survey survey) throws RemoteException {
        var participants = survey.getParticipants();
        if (username == null || username.isEmpty() || participants == null) {
            throw new IllegalArgumentException("Username cannot be null or empty, and participants cannot be null");
        }
        for (Membership participant : participants) {
            if (participant.getUsername().equals(username)) {
                return participant.hasJoined();
            }
        }
        return false;
    }

    @Override
    public boolean isSurveyOwner(String username, Survey survey) throws RemoteException {
        return survey.getOwnerUsername().equals(username);
    }
}