package repository;

import model.DateOption;
import model.Participation;
import model.Survey;
import model.User;

import java.util.List;

public interface SurveyData {
    List<Survey> getAllSurveys(String username) throws Exception;
    List<Survey> getOwnSurveys(String username) throws Exception;
    List<Survey> getOpenSurveys(String username) throws Exception;
    List<Survey> getFinishedSurveys(String username) throws Exception;
    List<Survey> getSurveysById(List<String> surveyIds) throws Exception;
    Survey getSurveyById(String surveyId) throws Exception;
    void createSurvey(Survey survey) throws Exception;
    void updateSurvey(Survey survey) throws Exception;
    void addDateOption(String surveyId, DateOption option) throws Exception;
    void removeDateOption(String surveyId, DateOption option) throws Exception;
    void setParticipation(String surveyId,  Participation participation) throws Exception;
    void removeParticipation(String surveyId,  Participation participation) throws Exception;
    void addParticipant(String surveyId, User user) throws Exception;
    void removeParticipant(String surveyId, User user) throws Exception;
    void updateSurveyStatus(String surveyId, Survey.SurveyStatus status) throws Exception;
    //void addParticipation(String surveyId, Participation votes) throws Exception;
    void deleteSurvey(String surveyId) throws Exception;
    void joinSurveyById(String surveyId, String username) throws Exception;
}