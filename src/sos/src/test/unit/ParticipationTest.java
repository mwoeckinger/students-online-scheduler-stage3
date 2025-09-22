package unit;

import model.DateOption;
import model.Participation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ParticipationTest {

    @Test
    public void ctor_withAllFields_correctlyInitializesParticipation() {
        var date1 = new DateOption(LocalDate.of(2025, 6, 11));
        var date2 = new DateOption(LocalDate.of(2025, 6, 12));
        var selected = List.of(date1, date2);
        var preferred = date1;
        var timestamp = LocalDateTime.now();

        var p = new Participation("mike", selected, preferred, timestamp);

        assertAll(
                () -> assertEquals("mike", p.getUsername()),
                () -> assertEquals(selected, p.getSelectedOptions()),
                () -> assertEquals(preferred, p.getPreferredOption()),
                () -> assertEquals(timestamp, p.getTimestamp())
        );
    }

    @Test
    public void setSelectedOptions_withNewList_updatesTimestamp() {
        var oldTimestamp = LocalDateTime.now().minusMinutes(10);
        var p = new Participation("lara", List.of(), null, oldTimestamp);
        var newOptions = List.of(new DateOption(LocalDate.of(2025, 6, 15)));

        p.setSelectedOptions(newOptions);

        assertAll(
                () -> assertEquals(newOptions, p.getSelectedOptions()),
                () -> assertTrue(p.getTimestamp().isAfter(oldTimestamp))
        );
    }

    @Test
    public void setPreferredOption_withNewOption_updatesTimestamp() {
        var oldTimestamp = LocalDateTime.now().minusMinutes(10);
        var p = new Participation("leo", List.of(), null, oldTimestamp);
        var newPreferred = new DateOption(LocalDate.of(2025, 6, 20));

        p.setPreferredOption(newPreferred);

        assertAll(
                () -> assertEquals(newPreferred, p.getPreferredOption()),
                () -> assertTrue(p.getTimestamp().isAfter(oldTimestamp))
        );
    }

    @Test
    public void hasSelected_and_prefers_returnCorrectValues() {
        var d1 = new DateOption(LocalDate.of(2025, 6, 11));
        var d2 = new DateOption(LocalDate.of(2025, 6, 12));
        var p = new Participation("emma", List.of(d1), d2, LocalDateTime.now());

        assertAll(
                () -> assertTrue(p.hasSelected(d1)),
                () -> assertFalse(p.hasSelected(d2)),
                () -> assertTrue(p.prefers(d2)),
                () -> assertFalse(p.prefers(d1))
        );
    }

    @Test
    public void hasSelected_withNullList_returnsFalse() {
        var d1 = new DateOption(LocalDate.of(2025, 6, 11));
        var p = new Participation("test", null, null, LocalDateTime.now());

        assertFalse(p.hasSelected(d1));
    }

    @Test
    public void prefers_withNullPreferred_returnsFalse() {
        var d1 = new DateOption(LocalDate.of(2025, 6, 11));
        var p = new Participation("test", List.of(d1), null, LocalDateTime.now());

        assertFalse(p.prefers(d1));
    }
}