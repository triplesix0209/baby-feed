package triplesix.babyfeed;

import org.json.JSONObject;

/** A complementary-feeding record with cooked/eaten/discarded amounts and a food note. */
final class MealRecords {
    static final String KIND = "meal";
    static final int MAX_FOOD_LENGTH = 200;

    static boolean isMeal(JSONObject event) {
        return KIND.equals(event.optString("kind"));
    }

    static void validate(JSONObject event) {
        try {
            String food = event.getString("food");
            if (event.getLong("at") <= 0
                    || food.trim().isEmpty()
                    || food.length() > MAX_FOOD_LENGTH
                    || FeedRules.consumed(event.getInt("preparedMl"), event.getInt("left"))
                            != event.getInt("consumed")) throw new IllegalArgumentException();
        } catch (Exception error) {
            throw new IllegalArgumentException("Dữ liệu bữa ăn không hợp lệ", error);
        }
    }
}
