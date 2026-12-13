package wildliferescue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TeamMatcher {
    public TeamMatcher() { }

    public List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> teams) {
        List<RescueTeam> matches = new ArrayList<>();
        for(RescueTeam team : teams) {
            if(isSuitable(incident, team)) {
                matches.add(team);
            }
        }
        return sortWorkload(matches);
    }

    private boolean isSuitable(RescueIncident incident, RescueTeam team) {
        if(!team.isAvailable()) {
            return false;
        }
        if (!team.getAnimalCategoreies().contains(incident.getAnimal().getAnimalType())) {
            return false;
        }
        for (String required : incident.getSpecialRequirements()) {
            if(!team.hasEquipment(required)) {
                return false;
            }
        }
        return true;
    }

    private List<RescueTeam> sortWorkload(List<RescueTeam> matches) {
        matches.sort(Comparator.comparingInt(RescueTeam::getCurrentWorkload));
        return matches;
    }
}
