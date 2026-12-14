package wildliferescue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class AnimalTest {

    @Test
    void validAnimalKeepsItsValues() {
        Animal animal = new Animal(AnimalType.BIRD, Condition.TRAPPED, 3);
        assertEquals(AnimalType.BIRD, animal.getAnimalType());
        assertEquals(Condition.TRAPPED, animal.getCondition());
        assertEquals(3, animal.getCount());
    }

    @Test
    void countBelowOneIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Animal(AnimalType.BIRD, Condition.INJURED, 0));
    }

    @Test
    void missingTypeOrConditionIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Animal(null, Condition.INJURED, 1));
        assertThrows(IllegalArgumentException.class, () -> new Animal(AnimalType.BIRD, null, 1));
    }

    @Test
    void setCountRejectsInvalidValueAndAcceptsValidValue() {
        Animal animal = new Animal(AnimalType.MAMMAL, Condition.ABANDONED, 1);
        assertThrows(IllegalArgumentException.class, () -> animal.setCount(-5));
        animal.setCount(4);
        assertEquals(4, animal.getCount());
    }

    @Test
    void setConditionChangesTheCondition() {
        Animal animal = new Animal(AnimalType.REPTILE, Condition.DISPLACED, 1);
        animal.setCondition(Condition.INJURED);
        assertEquals(Condition.INJURED, animal.getCondition());
    }
}