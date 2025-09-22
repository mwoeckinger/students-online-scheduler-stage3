package unit;

import model.DateOption;
import model.Membership;
import model.Participation;
import model.Survey;
import repository.impl.MockSurveyData;
import repository.impl.MockUserData;
import services.NotificationService;
import services.SurveyService;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import services.UserService;
import services.rmi.MockMailService;
import services.rmi.RemoteSurveyService;
import services.rmi.RemoteUserService;

import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RemoteSurveyServiceIT {

    private static SurveyService surveyService;

    @BeforeAll
    public static void connectToRmiServer() throws Exception {
        // Verbindung zum RMI-Server herstellen
        LocateRegistry.createRegistry(1099);
        // Mock-Repository für Umfragen
        MockSurveyData surveyRepo = new MockSurveyData();
        // Mock-Repository für Benutzer
        MockUserData userRepo = new MockUserData();
        NotificationService mailService = new MockMailService();
        UserService userService = new RemoteUserService(userRepo);  // RemoteUserService extends UnicastRemoteObject
        surveyService = new RemoteSurveyService(surveyRepo, mailService, userService); // RemoteSurveyService extends UnicastRemoteObject
        Naming.rebind("SurveyService", new RemoteSurveyService(surveyRepo, mailService, userService));

        surveyService = (SurveyService) Naming.lookup("rmi://localhost/SurveyService");
        assertNotNull(surveyService);
    }

    @Test
    public void createAndLoadSurvey_worksCorrectly() throws Exception {
        // 1. Erstelle Survey-Daten
        DateOption option = new DateOption(LocalDate.of(2025, 6, 30));
        Membership mike = new Membership("mike");
        mike.setJoined();

        List<DateOption> dateOptions = new ArrayList<>();
        dateOptions.add(option);

        List<Membership> participants = new ArrayList<>();
        participants.add(mike);

        List<Participation> votes = new ArrayList<>();

        Survey survey = new Survey(
                "integration123",
                "phil",
                "Integrationstest",
                "Dies ist ein Integrationstest",
                "Teststadt",
                dateOptions,
                participants,
                votes,
                LocalDateTime.now().plusDays(1),
                Survey.SurveyStatus.OPEN
        );

        // 2. Erstelle die Survey am Server
        surveyService.createSurvey(survey);

        // 3. Lade sie wieder zurück und prüfe
        Survey loaded = surveyService.getSurveyById("integration123");

        assertAll(
                () -> assertEquals("Integrationstest", loaded.getTitle()),
                () -> assertEquals("Teststadt", loaded.getLocation()),
                () -> assertEquals(1, loaded.getDateOptions().size()),
                () -> assertEquals("phil", loaded.getOwnerUsername())
        );
    }


    @Test
    public void setAndReadParticipation_roundTripSuccessful() throws Exception {
        // Vorbereitung
        DateOption option = new DateOption(LocalDate.of(2025, 7, 1));
List<DateOption> selectedOptions = new ArrayList<>();
        selectedOptions.add(option);
        Participation p = new Participation("mike", selectedOptions, option, LocalDateTime.now());

        // Aktion: Participation speichern
        surveyService.setParticipation("integration123", p);

        // Aktion: Survey abrufen
        Survey updated = surveyService.getSurveyById("integration123");
        List<Participation> votes = updated.getVotes();

        // Überprüfung
        assertEquals(1, votes.size());
        Participation stored = votes.get(0);
        assertEquals("mike", stored.getUsername());
        assertEquals(1, stored.getSelectedOptions().size());
        assertEquals(option.getStartDate(), stored.getSelectedOptions().get(0).getStartDate());
    }

    @Test
    public void updateSurvey_addsNewParticipantAndRemovesVotesOfOldOnes() throws Exception {
        Survey existing = surveyService.getSurveyById("integration123");


        Membership lara = new Membership("lara");
        Membership emma = new Membership("emma");
        List<Membership> participants = new ArrayList<>();
        participants.add(lara);
        participants.add(emma);
        lara.setJoined();
        existing.setParticipants(participants);

        // Mike hat vorher gevotet → sollte rausfallen
        surveyService.updateSurvey(existing);

        Survey updated = surveyService.getSurveyById("integration123");
        assertEquals(0, updated.getVotes().size());
        assertEquals("lara", updated.getParticipants().get(0).getUsername());
    }

    @Test
    public void updateSurvey_invalidSurvey_throwsRemoteException() {
        Survey invalid = new Survey();
        invalid.setTitle("Test");

        Exception ex = assertThrows(RemoteException.class, () -> surveyService.updateSurvey(invalid));
        assertNotNull(ex.getCause());
    }

    @Test
    public void createSurvey_missingTitle_throwsRemoteException() {
        Survey s = new Survey("idX", "phil", null, "desc", "Ort",
                List.of(new DateOption(LocalDate.now().plusDays(1))),
                List.of(new Membership("mike")),
                List.of(),
                LocalDateTime.now().plusDays(1),
                Survey.SurveyStatus.OPEN);

        assertThrows(RemoteException.class, () -> surveyService.createSurvey(s));
    }

    @Test
    public void hasJoined_userJoined_returnsTrue() throws Exception {
        Survey s = surveyService.getSurveyById("integration123");
        surveyService.joinSurveyById("integration123", "emma");
        assertTrue(surveyService.hasJoined("emma", surveyService.getSurveyById("integration123")));
    }

    @Test
    public void hasJoined_userNotInList_returnsFalse() throws Exception {
        Survey s = surveyService.getSurveyById("integration123");
        assertFalse(surveyService.hasJoined("nonexistent", s));
    }

    @Test
    public void isSurveyOwner_correctlyIdentifiesOwner() throws Exception {
        Survey s = surveyService.getSurveyById("integration123");
        assertTrue(surveyService.isSurveyOwner("phil", s));
        assertFalse(surveyService.isSurveyOwner("mike", s));
    }

    @Test
    public void deleteSurvey_removesSurveyFromRepo() throws Exception {
        Survey toDelete = new Survey(
                "tempId", "phil", "DeleteMe", "Desc", "Ort",
                List.of(new DateOption(LocalDate.now())),
                List.of(new Membership("phil")),
                List.of(),
                LocalDateTime.now().plusDays(1),
                Survey.SurveyStatus.OPEN);

        surveyService.createSurvey(toDelete);
        assertNotNull(surveyService.getSurveyById("tempId"));

        surveyService.deleteSurvey("tempId");

        assertThrows(RemoteException.class, () -> surveyService.getSurveyById("tempId"));
    }
}