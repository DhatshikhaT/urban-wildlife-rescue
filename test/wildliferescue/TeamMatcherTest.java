package wildliferescue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TeamMatcherTest {
    private final TeamMatcher matcher = new TeamMatcher();

    private RescueTeam team(String id, AnimalType type, String equipmentName)
            throws InvalidTeamException {
        return new RescueTeam(id, List.of("Member"), Set.of(type), Set.of("Skill"),
                List.of(new Equipment(id + "-E1", equipmentName)), 3);
    }

    private RescueIncident mammalNeedingCarrier() {
        return new RescueIncident("INC1", "Galle Road", true, List.of("Animal carrier"),
                new PublicReporter("Nimal", "0771234567"),
                new Animal(AnimalType.MAMMAL, Condition.INJURED, 1));
    }

    @Test
    void onlySuitableTeamsAreReturnedLightestWorkloadFirst() throws Exception {
        RescueTeam busy = team("BUSY", AnimalType.MAMMAL, "Animal carrier");
        busy.incrementWorkload();
        RescueTeam free = team("FREE", AnimalType.MAMMAL, "Animal carrier");
        RescueTeam unavailable = team("OFF", AnimalType.MAMMAL, "Animal carrier");
        unavailable.setStatus(TeamStatus.UNAVAILABLE);
        RescueTeam wrongAnimal = team("BIRDS", AnimalType.BIRD, "Animal carrier");
        RescueTeam noEquipment = team("NOGEAR", AnimalType.MAMMAL, "Rope");

        List<RescueTeam> matches = matcher.findSuitableTeams(mammalNeedingCarrier(),
                List.of(busy, free, unavailable, wrongAnimal, noEquipment));

        assertEquals(2, matches.size());
        assertEquals("FREE", matches.get(0).getTeamId());   // workload 0 first
        assertEquals("BUSY", matches.get(1).getTeamId());   // workload 1 second
    }

    @Test
    void noMatchGivesAnEmptyList() throws Exception {
        RescueTeam birdTeam = team("BIRDS", AnimalType.BIRD, "Rope");
        assertTrue(matcher.findSuitableTeams(mammalNeedingCarrier(), List.of(birdTeam)).isEmpty());
    }

    @Test
    void incidentWithoutSpecialRequirementsNeedsNoEquipment() throws Exception {
        RescueIncident incident = new RescueIncident("INC2", "Park", false, List.of(),
                new PublicReporter("Nimal", "0771234567"),
                new Animal(AnimalType.MAMMAL, Condition.DISPLACED, 1));
        List<RescueTeam> matches = matcher.findSuitableTeams(incident,
                List.of(team("NOGEAR", AnimalType.MAMMAL, "Rope")));
        assertEquals(1, matches.size());
    }
}