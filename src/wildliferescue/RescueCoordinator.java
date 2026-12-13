package wildliferescue;

import java.io.IOException;
import java.util.List;
import java.util.Set;

public class RescueCoordinator {
    private final String staffId;
    private final String name;
    private final IncidentManager manager;

    public RescueCoordinator(String staffId, String name, IncidentManager manager) {
        this.staffId = staffId;
        this.name = name;
        this.manager = manager;
    }

    public String getStaffId() {
        return staffId;
    }

    public String getName() {
        return name;
    }

    public List<RescueIncident> viewIncidents() {
        return manager.getIncidents();
    }

    public void registerTeam(String teamId, List<String> members, Set<AnimalType> animalCategories,
                             Set<String> rescueSkills, List<Equipment> equipment, int maximumIncidents)
            throws InvalidTeamException, DuplicateTeamIdException, IOException{
        RescueTeam team = new RescueTeam(teamId, members, animalCategories, rescueSkills, equipment, maximumIncidents);
        manager.registerTeam(team);
    }

    public List<RescueTeam> searchTeams(RescueIncident incident) throws IOException {
        return manager.searchAvailableTeams(incident);
    }

    public void assignTeam(RescueIncident incident, RescueTeam team)
            throws TeamUnavailableException, IOException {
        manager.assignTeam(incident, team);
    }

    public void generateReport(String filePath) throws IOException {
        manager.generateReport(filePath);
    }
}
