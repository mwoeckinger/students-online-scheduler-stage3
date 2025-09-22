package services;

import model.Membership;
import model.Participation;
import model.Survey;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface SurveyService extends Remote {

    // Umfragen laden
    List<Survey> getOwnSurveys(String username) throws RemoteException;
    List<Survey> getOpenSurveys(String username) throws RemoteException;
    List<Survey> getFinishedSurveys(String username) throws RemoteException;
    List<Survey> getAllSurveys(String username) throws RemoteException;
    Survey getSurveyById(String surveyId) throws RemoteException;

    // Erstellung & Änderungen
    void createSurvey(Survey newSurvey) throws RemoteException;
    void setParticipation(String surveyId, Participation vote) throws RemoteException;
    void deleteSurvey(String surveyId) throws RemoteException;
    void joinSurveyById(String surveyId, String username) throws RemoteException;
    void updateSurvey(Survey survey) throws RemoteException;

    // Prüfmethoden
    boolean hasJoined(String username, Survey survey) throws RemoteException;
    boolean isSurveyOwner(String username, Survey survey) throws RemoteException;
}