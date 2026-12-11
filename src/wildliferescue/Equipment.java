package wildliferescue;

public class Equipment {
    private final String equipmentId;
    private final String name;

    public Equipment(String equipmentId, String name) {
        this.equipmentId = equipmentId;
        this.name = name;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getName() {
        return name;
    }
}
