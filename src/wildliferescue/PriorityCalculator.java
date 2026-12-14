package wildliferescue;

public class PriorityCalculator {
    private static final String[] RISKY_PLACES = {"road", "highway", "river", "rooftop", "construction"};

    public PriorityCalculator() { }

    public int calculate(Animal animal, boolean immediateDanger, String location) {
        int score = switch(animal.getCondition()) {
            case INJURED -> 30;
            case TRAPPED -> 25;
            case ABANDONED -> 15;
            case DISPLACED -> 10;
        };
        if(immediateDanger){
            score += 30;
        }
        score += Math.min(animal.getCount() * 5, 20);
        String place = location.toLowerCase();
        for (String risky : RISKY_PLACES) {
            if (place.contains(risky)) {
                score += 20;
                break;
            }
        }
        return Math.min(score, 100);
    }

    public PriorityLevel classify(int score) {
        if (score >= 75) return PriorityLevel.CRITICAL;
        if (score >= 50) return PriorityLevel.HIGH;
        if (score >= 30) return PriorityLevel.MEDIUM;
        return PriorityLevel.LOW;
    }
}
