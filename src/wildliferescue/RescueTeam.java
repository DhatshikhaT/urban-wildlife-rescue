package wildliferescue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class RescueTeam implements CsvRecord {
    private final String teamId;
    private final List<String> members;
    private final Set<AnimalType> animalCategoreies;
    private final Set<String> rescueSkills;
    private final List<Equipment> equipment;
    private TeamStatus status;
    private final int maximumIncidents;
    private int currentWorkload;

    public RescueTeam(String teamId, List<String> members, Set<AnimalType> animalCategoreies,
                      Set<String> rescueSkills, List<Equipment> equipment, int maximumIncidents)
            throws InvalidTeamException {
        if (teamId == null || teamId.isBlank()){
            throw new InvalidTeamException("Team ID cannot be blank");
        }

        if (members == null || members.isEmpty()) {
            throw new InvalidTeamException("A team needs at least one number");
        }

        if (animalCategoreies == null || animalCategoreies.isEmpty()){
            throw new InvalidTeamException("A team must handle at least one animal category");
        }

        if (maximumIncidents < 1) {
            throw new InvalidTeamException("Maximum incidents must be at least 1");
        }

        this.teamId = teamId.trim();
        this.members = new ArrayList<>(members);
        this.animalCategoreies = new HashSet<>(animalCategoreies);

        if(rescueSkills == null) {
            this.rescueSkills = new HashSet<>();
        } else {
            this.rescueSkills = new HashSet<>(rescueSkills);
        }

        if(equipment == null) {
            this.equipment = new ArrayList<>();
        } else {
            this.equipment = new ArrayList<>(equipment);
        }

        this.maximumIncidents = maximumIncidents;
        this.status = TeamStatus.AVAILABLE;
        this.currentWorkload = 0;
    }

    public String getTeamId() {
        return teamId;
    }

    public List<String> getMembers() {
        return new ArrayList<>(members);
    }

    public Set<AnimalType> getAnimalCategoreies() {
        return new HashSet<>(animalCategoreies);
    }

    public Set<String> getRescueSkills() {
        return new HashSet<>(rescueSkills);
    }

    public List<Equipment> getEquipment() {
        return new ArrayList<>(equipment);
    }

    public TeamStatus getStatus() {
        return status;
    }

    public void setStatus(TeamStatus status) {
        this.status = status;
    }

    public int getMaximumIncidents() {
        return maximumIncidents;
    }

    public int getCurrentWorkload() {
        return currentWorkload;
    }

    public boolean hasEquipment(String name) {
        for(Equipment item : equipment) {
            if(item.getName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }
        return false;
    }
    public boolean isAvailable() {
        return status == TeamStatus.AVAILABLE && currentWorkload < maximumIncidents;
    }

    public void incrementWorkload() {
        currentWorkload++;
        if (currentWorkload >= maximumIncidents) {
            status = TeamStatus.ASSIGNED;
        }
    }

    public void decrementWorkload() {
        if(currentWorkload > 0) {
            currentWorkload--;
        }
    }

    @Override
    public String toCsvLine() {
        String types = animalCategoreies.stream().map(Enum::name).collect(Collectors.joining(";"));
        String gear = equipment.stream()
                .map(e -> CsvRecord.clean(e.getEquipmentId()) + ":" + CsvRecord.clean(e.getName()))
                .collect(Collectors.joining(";"));
        return String.join(",",
                teamId,
                CsvRecord.clean(String.join(";", members)),
                types,
                CsvRecord.clean(String.join(";", rescueSkills)),
                gear,
                status.name(),
                String.valueOf(maximumIncidents),
                String.valueOf(currentWorkload));
    }
}
