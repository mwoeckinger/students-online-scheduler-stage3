package unit;

import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SurveyTest {

    private Survey survey;
    private DateOption option1;
    private DateOption option2;
    private Participation vote1;
    private Participation vote2;
    private LocalDateTime closingDateTime;

    @BeforeEach
    void setUp() {
        option1 = new DateOption(LocalDate.of(2025, 6, 20), LocalTime.of(10, 0));
        option2 = new DateOption(LocalDate.of(2025, 6, 21), LocalTime.of(14, 0));
        closingDateTime = LocalDateTime.of(2025, 6, 30, 12, 0);

        survey = new Survey("test123", "mike", "Test Survey", "Beschreibung", "Hagenberg",
                List.of(option1, option2), List.of("mike", "lara"), closingDateTime);

        vote1 = new Participation("mike", List.of(option1), option1, LocalDateTime.now());
        vote2 = new Participation("lara", List.of(option2), option2, LocalDateTime.now());

        survey.setVotes(List.of(vote1, vote2));
    }

    @Test
    void getTitle_validSurvey_returnsExpectedMetadata() {
        assertAll(
                () -> assertEquals("Test Survey", survey.getTitle()),
                () -> assertEquals("Beschreibung", survey.getDescription()),
                () -> assertEquals("Hagenberg", survey.getLocation()),
                () -> assertEquals("mike", survey.getOwnerUsername()),
                () -> assertEquals(closingDateTime, survey.getClosingDateTime()),
                () -> assertEquals(Survey.SurveyStatus.OPEN, survey.getStatus()),
                () -> assertEquals("test123", survey.getSurveyId())
        );
    }

    @Test
    void ctor_withFullArguments_initializesCorrectly() {
        DateOption o1 = new DateOption(LocalDate.of(2025, 6, 10));
        Membership m1 = new Membership("mike");
        Participation v1 = new Participation("mike", List.of(o1), o1, LocalDateTime.now());
        LocalDateTime deadline = LocalDateTime.of(2025, 6, 30, 12, 0);

        Survey s = new Survey("idX", "mike", "Titel", "Desc", "Ort",
                List.of(o1), List.of(m1), List.of(v1), deadline, Survey.SurveyStatus.FINISHED);

        assertAll(
                () -> assertEquals("idX", s.getSurveyId()),
                () -> assertEquals("mike", s.getOwnerUsername()),
                () -> assertEquals("Titel", s.getTitle()),
                () -> assertEquals("Desc", s.getDescription()),
                () -> assertEquals("Ort", s.getLocation()),
                () -> assertEquals(1, s.getDateOptions().size()),
                () -> assertEquals(1, s.getParticipants().size()),
                () -> assertEquals(1, s.getVotes().size()),
                () -> assertEquals(deadline, s.getClosingDateTime()),
                () -> assertEquals(Survey.SurveyStatus.FINISHED, s.getStatus())
        );
    }

    @Test
    void ctor_default_initializesFieldsToNullOrDefault() {
        Survey s = new Survey();

        assertAll(
                () -> assertNull(s.getSurveyId()),
                () -> assertNull(s.getOwnerUsername()),
                () -> assertNull(s.getTitle()),
                () -> assertNull(s.getDescription()),
                () -> assertNull(s.getLocation()),
                () -> assertNull(s.getDateOptions()),
                () -> assertNull(s.getParticipants()),
                () -> assertNull(s.getVotes()),
                () -> assertNull(s.getClosingDateTime()),
                () -> assertNull(s.getPreferredDateOption()), // preferredOption wird aus null Votes/Options berechnet
                () -> assertEquals(Survey.SurveyStatus.OPEN, s.getStatus())
        );
    }
    @Test
    void getPreferredDateOption_validVotes_returnsCorrectOption() {
        assertEquals(option1, survey.getPreferredDateOption());
    }

    @Test
    void getParticipationRate_twoOutOfTwo_returns100Percent() {
        String rate = survey.getParticipationRate();
        assertAll(
                () -> assertTrue(rate.contains("2/2")),
                () -> assertTrue(rate.contains("100,0%"))
        );
    }

    @Test
    void getRelativeVotes_validVotes_returnsExpectedPercentages() {
        assertAll(
                () -> assertEquals(50.0, survey.getRelativeVotes(option1)),
                () -> assertEquals(50.0, survey.getRelativeVotes(option2))
        );
    }

    @Test
    void setStatus_closedByCreator_updatesStatus() {
        survey.setStatus(Survey.SurveyStatus.CLOSED_BY_CREATOR);
        assertEquals(Survey.SurveyStatus.CLOSED_BY_CREATOR, survey.getStatus());
    }

    @Test
    void setTitle_emptyString_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> survey.setTitle(""));
    }

    @Test
    void setDescription_blankString_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> survey.setDescription(" "));
    }

    @Test
    void setClosingDateTime_pastDate_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                survey.setClosingDateTime(LocalDateTime.of(2000, 1, 1, 0, 0)));
    }

    @Test
    void setVotes_null_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> survey.setVotes(null));
    }

    @Test
    void setDateOptions_null_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> survey.setDateOptions(null));
    }

    @Test
    void isSurveyOwner_withCorrectAndWrongUser_returnsExpected() {
        assertAll(
                () -> assertTrue(survey.isSurveyOwner("mike")),
                () -> assertFalse(survey.isSurveyOwner("lara"))
        );
    }

    @Test
    void getPreferredDateOption_emptyVotes_returnsNull() {
        Survey emptyVotes = new Survey("s1", "m", "t", "d", "l",
                List.of(option1, option2), List.of("mike"), closingDateTime);
        emptyVotes.setVotes(List.of());
        assertNull(emptyVotes.getPreferredDateOption());
    }

    @Test
    void getPreferredDateOption_emptyOptions_returnsNull() {
        Survey noOptions = new Survey("s2", "m", "t", "d", "l",
                List.of(), List.of("mike"), closingDateTime);
        noOptions.setVotes(List.of(vote1));
        assertNull(noOptions.getPreferredDateOption());
    }

    @Test
    void setStatus_null_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> survey.setStatus(null));
    }

    @Test
    void getRelativeVotes_forUnusedOption_returnsZero() {
        DateOption unused = new DateOption(LocalDate.of(2025, 6, 30), LocalTime.of(8, 0));
        assertEquals(0.0, survey.getRelativeVotes(unused));
    }

    @Test
    void getVotesForOption_withNull_returnsEmptyList() {
        assertTrue(survey.getVotesForOption(null).isEmpty());
    }

    @Test
    void getPreferredDateOption_equalVotesPreferredWins_returnsCorrect() {
        Participation vote3 = new Participation("leo", List.of(option1, option2), option2, LocalDateTime.now());
        survey.setVotes(List.of(vote1, vote2, vote3));
        assertEquals(option2, survey.getPreferredDateOption());
    }

    @Test
    void getPreferredDateFormatted_noPreferred_returnsNull() {
        Survey s = new Survey("id", "m", "t", "d", "loc",
                List.of(option1), List.of("mike"), LocalDateTime.now().plusDays(1));
        s.setVotes(List.of()); // no votes = no preferred
        assertNull(s.getPreferredDateFormatted());
    }

    @Test
    void setParticipants_replacesExistingList() {
        Membership m = new Membership("x");
        survey.setParticipants(List.of(m));
        assertAll(
                () -> assertEquals(1, survey.getParticipants().size()),
                () -> assertEquals("x", survey.getParticipants().get(0).getUsername())
        );
    }

    @Test
    void toString_validSurvey_containsTitleAndPreferred() {
        String s = survey.toString();
        assertAll(
                () -> assertTrue(s.contains("Test Survey")),
                () -> assertTrue(s.contains(option1.toString()))
        );
    }

    @Test
    void setDescription_withValidInput_setsDescription() {
        survey.setDescription("Neue Beschreibung");
        assertEquals("Neue Beschreibung", survey.getDescription());
    }

    @Test
    void setTitle_withValidInput_setsTitle() {
        survey.setTitle("Neue Umfrage");
        assertEquals("Neue Umfrage", survey.getTitle());
    }

    @Test
    void setLocation_withValidInput_setsLocation() {
        survey.setLocation("Linz");
        assertEquals("Linz", survey.getLocation());
    }

    @Test
    void setLocation_withEmptyString_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> survey.setLocation(""));
    }

    @Test
    void setClosingDateTime_withValidFutureDate_setsClosingDateTime() {
        LocalDateTime newClosing = LocalDateTime.of(2025, 7, 1, 12, 0);
        survey.setClosingDateTime(newClosing);
        assertEquals(newClosing, survey.getClosingDateTime());
    }

    @Test
    void setClosingDateTime_withInvalidPastDate_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                survey.setClosingDateTime(LocalDateTime.of(2020, 1, 1, 0, 0)));
    }

    @Test
    void getVotesForOption_withValidOption_returnsMatchingVotes() {
        // Annahme: vote1 hat option1 gewählt
        List<Participation> result = survey.getVotesForOption(option1);

        assertAll(
                () -> assertEquals(1, result.size()),
                () -> assertTrue(result.contains(vote1)),
                () -> assertFalse(result.contains(vote2))
        );
    }

    @Test
    void setDateOptions_withValidList_updatesDateOptions() {
        DateOption newOption = new DateOption(LocalDate.of(2025, 6, 22), LocalTime.of(15, 0));
        survey.setDateOptions(List.of(newOption));

        assertAll(
                () -> assertEquals(1, survey.getDateOptions().size()),
                () -> assertEquals(newOption, survey.getDateOptions().get(0))
        );
    }


}