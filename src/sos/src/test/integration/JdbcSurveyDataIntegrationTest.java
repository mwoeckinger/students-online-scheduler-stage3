package integration;// file: src/test/java/repository/impl/integration.JdbcSurveyDataIntegrationTest.java
import model.User;
import model.DateOption;
import model.Membership;
import model.Participation;
import model.Survey;
import org.junit.jupiter.api.*;
import repository.impl.JdbcSurveyData;


import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class JdbcSurveyDataIntegrationTest {
    private static JdbcSurveyData repo;

    @BeforeAll
    static void initSchema() throws Exception {
        repo = new JdbcSurveyData(
                "jdbc:mariadb://localhost:3306/SosDb", "root", "sos"
        );

        // Daten zurücksetzen
        var is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("reset-data.sql");
        assertNotNull(is, "reset-data.sql nicht gefunden unter src/test/resources/scripts/");

        try (var conn = repo.getConnection();
             var stmt = conn.createStatement();
             var in = new BufferedReader(new InputStreamReader(is))) {

            String line;
            StringBuilder sb = new StringBuilder();
            while ((line = in.readLine()) != null) {
                line = line.trim();
                // überspringe Kommentare und leere Zeilen
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }
                sb.append(line).append(' ');
                // am Semikolon ausführen
                if (line.endsWith(";")) {
                    String sql = sb.toString();
                    stmt.execute(sql);
                    sb.setLength(0);
                }
            }
        }
    }



    @Test
    void testGetSurveyById() throws Exception {
        Survey s1 = repo.getSurveyById("s1");

        // Grunddaten
        assertAll("Grunddaten der Umfrage",
                () -> assertEquals("Umfrage 1", s1.getTitle(),     "Titel"),
                () -> assertEquals("Hagenberg",  s1.getLocation(),  "Ort"),
                () -> assertEquals(3,            s1.getDateOptions().size(),   "Anzahl DateOptions"),
                () -> assertEquals(4,            s1.getParticipants().size(),  "Anzahl Teilnehmer")
        );

        // Stimmen von Mike
        Participation mike = s1.getVotes().stream()
                .filter(v -> v.getUsername().equals("mike"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Mike hat keine Stimme abgegeben"));

        List<DateOption> opts = mike.getSelectedOptions();
        assertAll("Stimmen von Mike",
                () -> assertEquals(2,                  opts.size(),                    "Mike muss genau 2 Optionen gewählt haben"),
                () -> assertTrue(opts.contains(s1.getDateOptions().get(0)), "Option 1 gewählt?"),
                () -> assertTrue(opts.contains(s1.getDateOptions().get(1)), "Option 2 gewählt?"),
                () -> assertEquals(s1.getDateOptions().get(0), mike.getPreferredOption(),  "Bevorzugte Option")
        );
    }

    @Test
    void testCreateSurvey() throws Exception {
        String txId = "tx_create";
        Survey tx = new Survey(
                txId, "max", "CreateTest", "Desc", "Wels",
                List.of(
                        new DateOption(LocalDate.now().plusDays(1)),
                        new DateOption(LocalDate.now().plusDays(2), LocalTime.of(14, 0))
                ),
                List.of("max", "lara"),
                LocalDateTime.now().plusDays(5)
        );
        tx.setStatus(Survey.SurveyStatus.OPEN);

        // Execute
        repo.createSurvey(tx);

        // Verify
        Survey loaded = repo.getSurveyById(txId);

        assertAll("Erstellte Umfrage prüfen",
                () -> assertEquals("CreateTest", loaded.getTitle(),            "Titel muss stimmen"),
                () -> assertEquals(2,            loaded.getDateOptions().size(), "Anzahl DateOptions"),
                () -> assertEquals(2,            loaded.getParticipants().size(), "Anzahl Teilnehmer")
        );
    }

    @Test
    void testUpdateSurvey() throws Exception {
        // Vorbereitung: lege eine Umfrage an
        String txId = "tx_update";
        Survey tx = new Survey(
                txId, "max", "UpdateTest", "Desc", "Linz",
                List.of(
                        new DateOption(LocalDate.now().plusDays(3)),
                        new DateOption(LocalDate.now().plusDays(4), LocalTime.of(15, 0))
                ),
                List.of("max", "lara"),
                LocalDateTime.now().plusDays(7)
        );
        tx.setStatus(Survey.SurveyStatus.OPEN);
        repo.createSurvey(tx);

        // Änderung: entferne zweite Option, ändere Titel, entferne "lara" als Teilnehmer
        Survey toUpdate = repo.getSurveyById(txId);
        assertEquals(2, toUpdate.getDateOptions().size());
        toUpdate.setTitle("UpdateTest-2");
        toUpdate.getDateOptions().remove(1);
        toUpdate.getParticipants().removeIf(m -> Objects.equals(m.getUsername(), "lara"));
        // Führe Update aus
        repo.updateSurvey(toUpdate);

        // Prüfen
        Survey reloaded = repo.getSurveyById(txId);
        assertAll("Aktualisierte Umfrage prüfen",
                () -> assertEquals("UpdateTest-2", reloaded.getTitle(),            "Titel muss aktualisiert sein"),
                () -> assertEquals(1,              reloaded.getDateOptions().size(), "Es darf nur noch 1 DateOption geben"),
                () -> assertEquals(1,              reloaded.getParticipants().size(),"Es darf nur noch 1 Teilnehmer geben")
        );
    }

    @Test
    void testDeleteSurvey() throws Exception {
        // Vorbereitung: lege eine Umfrage an
        String txId = "tx_delete";
        Survey tx = new Survey(
                txId, "max", "DeleteTest", "Desc", "Traun",
                List.of(new DateOption(LocalDate.now().plusDays(2))),
                List.of("max"),
                LocalDateTime.now().plusDays(6)
        );
        tx.setStatus(Survey.SurveyStatus.OPEN);
        repo.createSurvey(tx);

        // Löschen
        repo.deleteSurvey(txId);

        // Danach darf sie nicht mehr existieren
        assertThrows(Exception.class,
                () -> repo.getSurveyById(txId)
        );
    }
    @Test
    void testAddRemoveDateOption() throws Exception {
        // anlegen
        Survey tmp = new Survey(
                "tx2","mike","OptTest","", "Traun",
                List.of(), List.of("mike"), LocalDateTime.now().plusDays(3)
        );
        tmp.setStatus(Survey.SurveyStatus.OPEN);
        repo.createSurvey(tmp);

        // add
        DateOption newOpt = new DateOption(LocalDate.of(2025,11,11));
        repo.addDateOption("tx2", newOpt);
        assertTrue(repo.getSurveyById("tx2").getDateOptions().contains(newOpt));

        // remove
        repo.removeDateOption("tx2", newOpt);
        assertFalse(repo.getSurveyById("tx2").getDateOptions().contains(newOpt));
    }

    @Test
    void testAddRemoveParticipantAndJoin() throws Exception {
        Survey tmp = new Survey(
                "tx3","lara","PartTest","", "Linz",
                List.of(new DateOption(LocalDate.of(2025,12,12))), List.of(), LocalDateTime.now().plusDays(4)
        );
        tmp.setStatus(Survey.SurveyStatus.OPEN);
        repo.createSurvey(tmp);

        // add participant
        repo.addParticipant("tx3", new User("max", null, null, null, null));
        List<Membership> parts = repo.getSurveyById("tx3").getParticipants();
        assertTrue(parts.stream().anyMatch(m -> m.getUsername().equals("max") && !m.hasJoined()));

        // join
        repo.joinSurveyById("tx3", "max");
        assertTrue(repo.getSurveyById("tx3").getParticipants()
                .stream().filter(m->m.getUsername().equals("max"))
                .findFirst().get().hasJoined());

        // remove
        repo.removeParticipant("tx3", new User("max", null, null, null, null));
        assertFalse(repo.getSurveyById("tx3").getParticipants()
                .stream().anyMatch(m->m.getUsername().equals("max")));
    }

    @Test
    void testGetAllOwnOpenFinished() throws Exception {
        // getAllSurveys(mike) sollte mindestens "s1" enthalten
        List<Survey> all = repo.getAllSurveys("mike");
        assertTrue(all.stream().anyMatch(s->s.getSurveyId().equals("s1")));

        List<Survey> own  = repo.getOwnSurveys("mike");
        assertTrue(own.stream().allMatch(s->s.getOwnerUsername().equals("mike")));

        List<Survey> open = repo.getOpenSurveys("mike");
        assertTrue(open.stream().allMatch(s->s.getStatus()==Survey.SurveyStatus.OPEN));

        List<Survey> fin  = repo.getFinishedSurveys("mike");
        assertTrue(fin.stream().allMatch(s->s.getStatus()!=Survey.SurveyStatus.OPEN
                || s.getClosingDateTime().isBefore(LocalDateTime.now())));
    }
}