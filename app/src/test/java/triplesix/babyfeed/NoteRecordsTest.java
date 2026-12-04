package triplesix.babyfeed;

import static org.junit.Assert.*;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.UUID;

public class NoteRecordsTest {
    private static JSONObject note() throws Exception {
        return new JSONObject()
                .put("schema", 1)
                .put("id", UUID.randomUUID().toString())
                .put("created", 1)
                .put("kind", NoteRecords.KIND)
                .put("at", 1000)
                .put("text", "Bé hơi sốt, theo dõi thêm.");
    }

    @Test
    public void validNotePassesEventRules() throws Exception {
        EventRules.validate(note());
    }

    @Test
    public void rejectsEmptyNote() throws Exception {
        JSONObject event = note().put("text", "   ");
        assertThrows(IllegalArgumentException.class, () -> EventRules.validate(event));
    }

    @Test
    public void rejectsOverlongNote() throws Exception {
        JSONObject event = note().put("text", "x".repeat(NoteRecords.MAX_NOTE_LENGTH + 1));
        assertThrows(IllegalArgumentException.class, () -> EventRules.validate(event));
    }

    @Test
    public void deletedEventCanContainOnlyNotes() throws Exception {
        JSONObject event =
                new JSONObject()
                        .put("schema", 1)
                        .put("id", UUID.randomUUID().toString())
                        .put("created", 2)
                        .put("kind", "deleted")
                        .put("notes", new JSONArray().put(note().getString("id")));
        EventRules.validate(event);
    }

    @Test
    public void deletedEventRejectsInvalidNoteId() throws Exception {
        JSONObject event =
                new JSONObject()
                        .put("schema", 1)
                        .put("id", UUID.randomUUID().toString())
                        .put("created", 2)
                        .put("kind", "deleted")
                        .put("notes", new JSONArray().put("not-a-uuid"));
        assertThrows(IllegalArgumentException.class, () -> EventRules.validate(event));
    }
}
