package util;

import repository.impl.JdbcSurveyData;
import repository.impl.JdbcUserData;
import services.rmi.MockMailService;
import repository.impl.MockUserData;
import repository.impl.MockSurveyData;
import services.*;
import services.rmi.RemoteSurveyService;
import services.rmi.RemoteUserService;

import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.RemoteException;

public class ServiceFactory {

    private static SurveyService surveyService;
    private static UserService userService;
    private static NotificationService mailService;

    private static final String CONNECTION_STRING =
            "jdbc:mariadb://localhost/SosDb";
    private static final String USER_NAME = "sos";
    private static final String PASSWORD = "sos";
    static {
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    public static void initServer() throws RemoteException, MalformedURLException {
//        var userRepo = new MockUserData();
//        var surveyRepo = new MockSurveyData();
        //jdbc repositories
        var userRepo = new JdbcUserData(CONNECTION_STRING, USER_NAME, PASSWORD);
        var surveyRepo = new JdbcSurveyData(CONNECTION_STRING, USER_NAME, PASSWORD);

        //check if the database is reachable
        try {
            userRepo.userNameExists("test"); // This will throw an exception if the database is not reachable
            System.out.println("Database connection successful.");
        } catch (Exception e) {
            System.err.println("Failed to connect to the database: " + e.getMessage());
            throw new RemoteException("Database connection failed", e);
        }
        mailService = new MockMailService();
        userService = new RemoteUserService(userRepo);  // RemoteUserService extends UnicastRemoteObject
        surveyService = new RemoteSurveyService(surveyRepo, mailService, userService); // RemoteSurveyService extends UnicastRemoteObject

        System.out.println("Services initializing...");
        Naming.rebind("rmi://127.0.0.1:1099/UserService", userService);
        System.out.println("UserService bound to RMI registry");
        Naming.rebind("rmi://127.0.0.1:1099/SurveyService", surveyService);
        System.out.println("SurveyService bound to RMI registry");
    }

    // Remote-Modus mit RMI
    public static void initCLient(String url) throws Exception {

        userService = (UserService) Naming.lookup(url + "/UserService");
        if (userService != null) {
            System.out.println("UserService successfully looked up from RMI registry");
        } else {
            System.out.println("Failed to look up UserService from RMI registry");
        }
        surveyService = (SurveyService) Naming.lookup(url + "/SurveyService");
        if (surveyService != null) {
            System.out.println("SurveyService successfully looked up from RMI registry");
        } else {
            System.out.println("Failed to look up SurveyService from RMI registry");
        }

        //mailService = (NotificationService) Naming.lookup(url + "/mail");

        if (userService == null || surveyService == null ) {
            throw new Exception("Failed to initialize services from RMI registry");
        }

    }

    public static SurveyService getSurveyService() {
        return surveyService;
    }

    public static UserService getUserService() {
        return userService;
    }

//    public static AuthenticationService getAuthenticationService() {
//        return authenticationService;
//    }

    public static NotificationService getMailService() {
        return mailService;
    }
}