package unit;

import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.SurveyData;
import services.NotificationService;
import services.UserService;
import services.rmi.RemoteSurveyService;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SurveyServiceTest {

    private SurveyData surveyRepo;
    private RemoteSurveyService surveyService;
    private NotificationService mailService;
    private UserService userService;

    private Survey exampleSurvey;
    private DateOption dateOption;

    @BeforeEach
    public void setUp() throws RemoteException {
        surveyRepo = mock(SurveyData.class);
        mailService = mock(NotificationService.class);
        userService = mock(UserService.class);
        surveyService = new RemoteSurveyService(surveyRepo, mailService, userService);

        dateOption = new DateOption(LocalDate.of(2025, 6, 20), LocalTime.of(10, 0));

        exampleSurvey = new Survey(
                "s1", "mike", "Test", "Beschreibung", "Ort",
                List.of(dateOption), List.of("mike", "lara"), LocalDateTime.now().plusDays(5)
        );
    }

    @Test
    public void getSurveyById_validId_returnsSurvey() throws Exception {
        when(surveyRepo.getSurveyById("s1")).thenReturn(exampleSurvey);

        Survey result = surveyService.getSurveyById("s1");

        assertNotNull(result);
        assertEquals("s1", result.getSurveyId());
    }

    @Test
    public void getOwnSurveys_validUser_filtersByOwner() throws Exception {
        when(surveyRepo.getOwnSurveys("mike")).thenReturn(List.of(exampleSurvey));

        List<Survey> result = surveyService.getOwnSurveys("mike");

        assertEquals(1, result.size());
        assertEquals("s1", result.get(0).getSurveyId());
    }

    @Test
    public void getOpenSurveys_validUser_filtersByJoinedOrOwner() throws Exception {
        Survey joined = new Survey("s1", "lara", "Test", "Desc", "Ort", List.of(dateOption), List.of("mike"), LocalDateTime.now().plusDays(1));

        // mike als Teilnehmer: gejoined nachträglich setzen
        joined.getParticipants().stream()
                .filter(m -> m.getUsername().equals("mike"))
                .findFirst()
                .ifPresent(Membership::setJoined);

        when(surveyRepo.getOpenSurveys("mike")).thenReturn(List.of(exampleSurvey, joined));

        List<Survey> result = surveyService.getOpenSurveys("mike");

        assertEquals(2, result.size()); // Owner von exampleSurvey + joined zu joined
    }

    @Test
    public void getFinishedSurveys_validUser_filtersCorrectly() throws Exception {
        Membership m = new Membership("mike");
        m.setJoined();

        Survey s = new Survey(
                "s2", "lara", "Fertig", "Desc", "Ort",
                List.of(dateOption),
                List.of(m),
                List.of(),
                LocalDateTime.now().minusDays(1),
                Survey.SurveyStatus.FINISHED
        );
        when(surveyRepo.getFinishedSurveys("mike")).thenReturn(List.of(s)); // exampleSurvey nicht relevant

        List<Survey> result = surveyService.getFinishedSurveys("mike");

        assertEquals(1, result.size());
        assertEquals("s2", result.get(0).getSurveyId());
    }

    @Test
    public void getAllSurveys_validUser_returnsFilteredSurveys() throws Exception {
        Membership m = new Membership("mike");
        m.setJoined();
        Survey s = new Survey("s3", "lara", "Alle", "Desc", "Ort",
                List.of(dateOption),
                List.of(m),
                List.of(),
                LocalDateTime.now().plusDays(1),
                Survey.SurveyStatus.OPEN
        );

        when(surveyRepo.getAllSurveys("mike")).thenReturn(List.of(s, exampleSurvey));
        List<Survey> result = surveyService.getAllSurveys("mike");
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(sv -> sv.getSurveyId().equals("s3")));
    }

    @Test
    public void getAllSurveys_nullUsername_throwsWrappedException() {
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.getAllSurveys(null));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    public void getFinishedSurveys_emptyOrNullUsername_throwsWrappedException() {
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.getFinishedSurveys(""));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    public void getOpenSurveys_nullUsername_throwsWrappedException() {
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.getOpenSurveys(null));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    public void getOwnSurveys_nullUsername_throwsWrappedException() {
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.getOwnSurveys(null));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }
    @Test
    public void getSurveyById_nullId_throwsWrappedIllegalArgumentException() {
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.getSurveyById(null));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    public void joinSurveyById_callsRepo() throws Exception {
        surveyService.joinSurveyById("s1", "mike");
        verify(surveyRepo).joinSurveyById("s1", "mike");
    }

    @Test
    public void deleteSurvey_deletesSuccessfully() throws Exception {
        surveyService.deleteSurvey("s1");
        verify(surveyRepo).deleteSurvey("s1");
    }

    @Test
    public void setParticipation_validVote_passesToRepo() throws Exception {
        Participation vote = new Participation("mike", List.of(dateOption), dateOption, LocalDateTime.now());

        surveyService.setParticipation("s1", vote);

        verify(surveyRepo).setParticipation("s1", vote);
    }

    @Test
    public void setParticipation_invalidVote_throwsWrappedIllegalArgumentException() {
        RemoteException ex = assertThrows(RemoteException.class, () ->
                surveyService.setParticipation("s1", new Participation(null, null, null, null)));

        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    public void updateSurvey_filtersNonParticipants() throws Exception {
        Participation vote = new Participation("mike", List.of(dateOption), dateOption, LocalDateTime.now());
        exampleSurvey.setVotes(List.of(vote,
                new Participation("notAllowed", List.of(dateOption), dateOption, LocalDateTime.now())));

        when(surveyRepo.getSurveyById("s1")).thenReturn(exampleSurvey);

        surveyService.updateSurvey(exampleSurvey);

        verify(surveyRepo).updateSurvey(argThat(s -> s.getVotes().size() == 1 &&
                s.getVotes().get(0).getUsername().equals("mike")));
    }

    @Test
    public void getOwnSurveys_emptyUsername_throwsWrappedIllegalArgumentException() {
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.getOwnSurveys(""));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    public void getOwnSurveys_repoThrowsException_throwsRemoteException() throws Exception {
        when(surveyRepo.getOwnSurveys("mike")).thenThrow(new RuntimeException("DB kaputt"));

        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.getOwnSurveys("mike"));
        assertTrue(ex.getMessage().contains("Fehler beim Laden eigener Umfragen"));
    }

    @Test
    public void createSurvey_nullSurvey_throwsWrappedIllegalArgumentException() {
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.createSurvey(null));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    public void createSurvey_missingTitleOrDescription_throwsWrappedIllegalArgumentException() {
        Survey invalidSurvey = new Survey("s1", "mike", null, null, "Ort",
                List.of(dateOption), List.of("mike"), LocalDateTime.now().plusDays(1));
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.createSurvey(invalidSurvey));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    public void createSurvey_mailServiceFails_throwsWrappedRemoteException() throws Exception {
        Survey s = new Survey("s1", "mike", "Titel", "Desc", "Ort",
                List.of(dateOption), List.of("lara"), LocalDateTime.now().plusDays(1));

        when(userService.getEmail("lara")).thenThrow(new RuntimeException("Fehler"));

        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.createSurvey(s));
        assertNotNull(ex.getCause());
        assertTrue(ex.getMessage().contains("Fehler beim Erstellen der Umfrage"));
    }

    @Test
    public void createSurvey_emptyParticipants_stillSucceeds() {
        Survey s = new Survey("s1", "mike", "Titel", "Desc", "Ort",
                List.of(dateOption), List.of(), LocalDateTime.now().plusDays(1));
        assertDoesNotThrow(() -> surveyService.createSurvey(s));
    }

    @Test
    public void updateSurvey_nullSurvey_throwsWrappedIllegalArgumentException() {
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.updateSurvey(null));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    public void updateSurvey_surveyIdNull_throwsWrappedIllegalArgumentException() {
        Survey s = new Survey(null, "mike", "Titel", "Desc", "Ort",
                List.of(dateOption), List.of("mike"), LocalDateTime.now().plusDays(1));
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.updateSurvey(s));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    public void updateSurvey_surveyNotFound_throwsWrappedIllegalArgumentException() throws Exception {
        when(surveyRepo.getSurveyById("s1")).thenReturn(null);
        exampleSurvey.setVotes(List.of());
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.updateSurvey(exampleSurvey));
        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    public void updateSurvey_votesNullOrEmpty_succeeds() throws Exception {
        exampleSurvey.setVotes(List.of());
        when(surveyRepo.getSurveyById("s1")).thenReturn(exampleSurvey);
        assertDoesNotThrow(() -> surveyService.updateSurvey(exampleSurvey));
    }

    @Test
    public void deleteSurvey_repoThrows_wrappedInRemoteException() throws Exception {
        doThrow(new RuntimeException("fail")).when(surveyRepo).deleteSurvey("s1");
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.deleteSurvey("s1"));
        assertNotNull(ex.getCause());
    }

    @Test
    public void joinSurveyById_repoThrows_wrappedInRemoteException() throws Exception {
        doThrow(new RuntimeException("fail")).when(surveyRepo).joinSurveyById("s1", "mike");
        RemoteException ex = assertThrows(RemoteException.class, () -> surveyService.joinSurveyById("s1", "mike"));
        assertNotNull(ex.getCause());
    }

    @Test
    public void hasJoined_userDidNotJoin_returnsFalse() throws Exception {
        Membership m = new Membership("lara"); // nicht gejoined
        Survey s = new Survey("s1", "mike", "Titel", "Desc", "Ort",
                List.of(dateOption), List.of("lara"), LocalDateTime.now().plusDays(1));
        assertFalse(surveyService.hasJoined("lara", s));
    }

    @Test
    public void hasJoined_userDidJoin_returnsTrue() throws Exception {
        Membership m = new Membership("lara");
        m.setJoined(); // wichtig!

        Survey s = new Survey("s1", "mike", "Titel", "Desc", "Ort",
                List.of(dateOption),
                List.of(m), // Übergib das echte Membership-Objekt
                List.of(), // keine Votes notwendig hier
                LocalDateTime.now().plusDays(1),
                Survey.SurveyStatus.OPEN);

        assertTrue(surveyService.hasJoined("lara", s));
    }

    @Test
    public void ctor_withNullParticipantUsernames_throwsNPE() {
        assertThrows(NullPointerException.class, () -> {
            new Survey("s1", "mike", "Titel", "Desc", "Ort",
                    List.of(dateOption), null, LocalDateTime.now().plusDays(1));
        });
    }

    @Test
    public void isSurveyOwner_ownerMatches_returnsTrue() throws Exception {
        assertTrue(surveyService.isSurveyOwner("mike", exampleSurvey));
    }

    @Test
    public void isSurveyOwner_ownerDoesNotMatch_returnsFalse() throws Exception {
        assertFalse(surveyService.isSurveyOwner("lara", exampleSurvey));
    }

    @Test
    public void isSurveyOwner_ownerIsNull_crashesWithNPE() throws Exception {
        Survey s = new Survey("s1", null, "Titel", "Desc", "Ort",
                List.of(dateOption), List.of("lara"), LocalDateTime.now().plusDays(1));
        assertThrows(NullPointerException.class, () -> surveyService.isSurveyOwner("lara", s));
    }
}
