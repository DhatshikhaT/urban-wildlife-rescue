package wildliferescue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RescueTeamTest {

    private RescueTeam newTeam(int maximum) throws InvalidTeamException {
        return new RescueTeam("T001", List.of("Amal"), Set.of(AnimalType.BIRD), Set.of("Climbing"),
                List.of(new Equipment("E1", "Climbing rope")), maximum);
    }

    @Test
    void newTeamIsAvailableWithNoWorkload() throws Exception {
        RescueTeam team = newTeam(2);
        assertEquals(TeamStatus.AVAILABLE, team.getStatus());
        assertEquals(0, team.getCurrentWorkload());
        assertTrue(team.isAvailable());
    }

    @Test
    void invalidTeamDetailsAreRejected() {
        assertThrows(InvalidTeamException.class, () -> new RescueTeam(" ", List.of("A"),
                Set.of(AnimalType.BIRD), Set.of(), List.of(), 2));
        assertThrows(InvalidTeamException.class, () -> new RescueTeam("T1", List.of(),
                Set.of(AnimalType.BIRD), Set.of(), List.of(), 2));
        assertThrows(InvalidTeamException.class, () -> new RescueTeam("T1", List.of("A"),
                Set.of(), Set.of(), List.of(), 2));
        assertThrows(InvalidTeamException.class, () -> new RescueTeam("T1", List.of("A"),
                Set.of(AnimalType.BIRD), Set.of(), List.of(), 0));
    }

    @Test
    void teamBecomesAssignedWhenWorkloadReachesTheMaximum() throws Exception {
        RescueTeam team = newTeam(2);
        team.incrementWorkload();
        assertTrue(team.isAvailable());                // 1 of 2
        team.incrementWorkload();
        assertEquals(TeamStatus.ASSIGNED, team.getStatus());
        assertFalse(team.isAvailable());               // 2 of 2
    }

    @Test
    void workloadNeverGoesBelowZero() throws Exception {
        RescueTeam team = newTeam(2);
        team.decrementWorkload();
        assertEquals(0, team.getCurrentWorkload());
    }

    @Test
    void unavailableTeamCannotTakeIncidents() throws Exception {
        RescueTeam team = newTeam(2);
        team.setStatus(TeamStatus.UNAVAILABLE);
        assertFalse(team.isAvailable());
    }

    @Test
    void equipmentSearchIgnoresCaseAndSpaces() throws Exception {
        RescueTeam team = newTeam(2);
        assertTrue(team.hasEquipment("climbing ROPE"));
        assertTrue(team.hasEquipment("  Climbing rope "));
        assertFalse(team.hasEquipment("Boat"));
    }

    @Test
    void gettersReturnCopiesSoTheTeamCannotBeChangedFromOutside() throws Exception {
        RescueTeam team = newTeam(2);
        List<String> members = team.getMembers();
        members.add("Intruder");
        assertEquals(1, team.getMembers().size());
        assertEquals(1, team.getEquipment().size());
    }

    @Test
    void csvLineHasTheExpectedFormat() throws Exception {
        assertEquals("T001,Amal,BIRD,Climbing,E1:Climbing rope,AVAILABLE,2,0",
                newTeam(2).toCsvLine());
    }
}