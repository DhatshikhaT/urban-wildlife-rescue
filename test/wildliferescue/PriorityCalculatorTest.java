package wildliferescue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PriorityCalculatorTest {
    private final PriorityCalculator calculator = new PriorityCalculator();

    @Test
    void injuredAnimalInDangerOnARoadIsCritical() {
        Animal animal = new Animal(AnimalType.MAMMAL, Condition.INJURED, 1);
        int score = calculator.calculate(animal, true, "Galle Road Colombo 03");
        assertEquals(85, score);                       // 30 + 30 + 5 + 20
        assertEquals(PriorityLevel.CRITICAL, calculator.classify(score));
    }

    @Test
    void abandonedAnimalWithNoDangerIsLow() {
        Animal animal = new Animal(AnimalType.MAMMAL, Condition.ABANDONED, 1);
        int score = calculator.calculate(animal, false, "Marina Dehiwala");
        assertEquals(20, score);                       // 15 + 5
        assertEquals(PriorityLevel.LOW, calculator.classify(score));
    }

    @Test
    void animalCountBonusIsCappedAtTwenty() {
        int four = calculator.calculate(new Animal(AnimalType.BIRD, Condition.DISPLACED, 4), false, "Park");
        int ten = calculator.calculate(new Animal(AnimalType.BIRD, Condition.DISPLACED, 10), false, "Park");
        assertEquals(30, four);
        assertEquals(four, ten);
    }

    @Test
    void riskyLocationIsFoundIgnoringCase() {
        Animal animal = new Animal(AnimalType.BIRD, Condition.DISPLACED, 1);
        assertEquals(35, calculator.calculate(animal, false, "RIVER side"));   // 10 + 5 + 20
        assertEquals(15, calculator.calculate(animal, false, "Quiet garden")); // 10 + 5
    }

    @Test
    void scoreNeverExceedsOneHundred() {
        Animal animal = new Animal(AnimalType.MAMMAL, Condition.INJURED, 50);
        int score = calculator.calculate(animal, true, "Highway rooftop");
        assertTrue(score <= 100);
        assertEquals(100, score);
    }

    @Test
    void classifyUsesTheCorrectBoundaries() {
        assertEquals(PriorityLevel.LOW, calculator.classify(0));
        assertEquals(PriorityLevel.LOW, calculator.classify(29));
        assertEquals(PriorityLevel.MEDIUM, calculator.classify(30));
        assertEquals(PriorityLevel.MEDIUM, calculator.classify(49));
        assertEquals(PriorityLevel.HIGH, calculator.classify(50));
        assertEquals(PriorityLevel.HIGH, calculator.classify(74));
        assertEquals(PriorityLevel.CRITICAL, calculator.classify(75));
        assertEquals(PriorityLevel.CRITICAL, calculator.classify(100));
    }
}