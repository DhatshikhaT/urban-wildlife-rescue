package wildliferescue;

public class Animal {
    private final AnimalType animalType;
    private Condition condition;
    private int count;

    public Animal(AnimalType animalType, Condition condition, int count) {
        if (animalType == null || condition == null) {
            throw new IllegalArgumentException("Animal type and condition are required");
        }
        if (count < 1) {
            throw new IllegalArgumentException("Animal count must be at least 1");
        }
        this.animalType = animalType;
        this.condition = condition;
        this.count = count;
    }

    public AnimalType getAnimalType() {
        return animalType;
    }

    public Condition getCondition() {
        return condition;
    }

    public void setCondition(Condition condition) {
        this.condition = condition;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        if(count < 1) {
            throw new IllegalArgumentException("Animal count must be at least 1");
        }
        this.count = count;
    }
}
