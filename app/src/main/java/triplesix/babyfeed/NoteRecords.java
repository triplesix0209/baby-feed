package triplesix.babyfeed;

import org.json.JSONObject;

/** A free-form note attached to a chosen point in time. */
final class NoteRecords {
    static final String KIND = "note";
    static final int MAX_NOTE_LENGTH = 1000;

    static boolean isNote(JSONObject event) {
        return KIND.equals(event.optString("kind"));
    }

    static void validate(JSONObject event) {
        try {
            String text = event.getString("text");
            if (event.getLong("at") <= 0
                    || text.trim().isEmpty()
                    || text.length() > MAX_NOTE_LENGTH) throw new IllegalArgumentException();
        } catch (Exception error) {
            throw new IllegalArgumentException("Dữ liệu ghi chú không hợp lệ", error);
        }
    }
}
