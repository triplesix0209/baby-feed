package triplesix.babyfeed;

import static org.junit.Assert.*;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.UUID;

public class MealRecordsTest {
    private static JSONObject meal() throws Exception {
        return new JSONObject()
                .put("schema", 1)
                .put("id", UUID.randomUUID().toString())
                .put("created", 1)
                .put("kind", MealRecords.KIND)
                .put("at", 1000)
                .put("food", "Cháo cá hồi")
                .put("preparedMl", 135)
                .put("consumed", 100)
                .put("left", 35);
    }

    @Test
    public void validMealPassesEventRules() throws Exception {
        JSONObject event = meal();
        EventRules.validate(event);
        assertEquals(100, event.getInt("consumed"));
    }

    @Test
    public void rejectsMissingFood() throws Exception {
        JSONObject event = meal().put("food", "   ");
        assertThrows(IllegalArgumentException.class, () -> EventRules.validate(event));
    }

    @Test
    public void rejectsInconsistentAmounts() throws Exception {
        JSONObject event = meal().put("consumed", 99);
        assertThrows(IllegalArgumentException.class, () -> EventRules.validate(event));
    }

    @Test
    public void rejectsOverlongFood() throws Exception {
        JSONObject event = meal().put("food", "x".repeat(MealRecords.MAX_FOOD_LENGTH + 1));
        assertThrows(IllegalArgumentException.class, () -> EventRules.validate(event));
    }

    @Test
    public void deletedEventCanContainOnlyMeals() throws Exception {
        JSONObject event =
                new JSONObject()
                        .put("schema", 1)
                        .put("id", UUID.randomUUID().toString())
                        .put("created", 2)
                        .put("kind", "deleted")
                        .put("meals", new JSONArray().put(meal().getString("id")));
        EventRules.validate(event);
    }

    @Test
    public void deletedEventRejectsInvalidMealId() throws Exception {
        JSONObject event =
                new JSONObject()
                        .put("schema", 1)
                        .put("id", UUID.randomUUID().toString())
                        .put("created", 2)
                        .put("kind", "deleted")
                        .put("meals", new JSONArray().put("not-a-uuid"));
        assertThrows(IllegalArgumentException.class, () -> EventRules.validate(event));
    }
}
