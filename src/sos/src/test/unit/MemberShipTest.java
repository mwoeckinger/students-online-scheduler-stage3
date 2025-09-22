package unit;

import model.Membership;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class MemberShipTest {

    @Test
    public void ctor_withUsername_initializesMembershipInInvitedState() {
        Membership m = new Membership("mike");

        assertAll(
                () -> assertEquals("mike", m.getUsername()),
                () -> assertFalse(m.hasJoined()),
                () -> assertNull(m.getJoinedAt()),
                () -> assertNotNull(m.getInvitedAt()),
                () -> assertTrue(m.getInvitedAt().isBefore(LocalDateTime.now().plusSeconds(1)))
        );
    }

    @Test
    public void setJoined_afterConstruction_updatesJoinedState() {
        Membership m = new Membership("lara");
        m.setJoined();

        assertAll(
                () -> assertTrue(m.hasJoined()),
                () -> assertNotNull(m.getJoinedAt()),
                () -> assertTrue(
                        m.getJoinedAt().isAfter(m.getInvitedAt()) ||
                                m.getJoinedAt().isEqual(m.getInvitedAt())
                )
        );
    }

    @Test
    public void toString_afterJoin_containsUsernameAndJoined() {
        Membership m = new Membership("nick");
        m.setJoined();

        String str = m.toString();
        assertAll(
                () -> assertTrue(str.contains("nick")),
                () -> assertTrue(str.contains("joined"))
        );
    }

    @Test
    public void toString_beforeJoin_containsUsernameAndInvited() {
        Membership m = new Membership("emma");

        String str = m.toString();
        assertAll(
                () -> assertTrue(str.contains("emma")),
                () -> assertTrue(str.contains("invited"))
        );
    }
}