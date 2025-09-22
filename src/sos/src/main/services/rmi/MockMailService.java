package services.rmi;

import services.NotificationService;

public class MockMailService implements NotificationService {



    public MockMailService() {

    }

    @Override
    public String toString() {
        return "MockMailService: This is a mock implementation for testing.";
    }



    public void sendSurveyInvite(String email, String surveyId, String surveyTitle, String closingDate) {
        // Hier könnte später echter Versand eingebaut werden
        // For now, we just simulate sending an email.

    }

    public void sendSurveyClosure(String email, String surveyId, String surveyTitle, String chosenDate) {
        // Hier könnte später echter Versand eingebaut werden
        // For now, we just simulate sending an email.
    }
}
