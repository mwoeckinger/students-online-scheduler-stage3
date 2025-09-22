package services;

public interface
NotificationService {
    // This interface can be expanded to include methods for sending emails, etc.
    // For now, it serves as a placeholder to define the contract for mail services.

    @Override
    String toString();

    void sendSurveyInvite(String email, String surveyId, String surveyTitle, String closingDate);
    void sendSurveyClosure(String email, String surveyId, String surveyTitle, String chosenDate);
}
