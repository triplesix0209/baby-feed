package triplesix.babyfeed;

import static org.junit.Assert.*;

import org.json.JSONObject;
import org.junit.Test;

import java.util.UUID;

public class DirectRecordTest {
    @Test
    public void finishedFeedIsValidWithoutPreparedStep() throws Exception {
        long at = 1_700_000_000_000L;
        int consumed = 100, discarded = 25;
        JSONObject event =
                new JSONObject()
                        .put("schema", 1)
                        .put("id", UUID.randomUUID().toString())
                        .put("created", at)
                        .put("kind", "finished")
                        .put("feed", UUID.randomUUID().toString())
                        .put("preparedAt", at)
                        .put("finishedAt", at)
                        .put("preparedMl", FeedRules.preparedFromConsumed(consumed, discarded))
                        .put("consumed", consumed)
                        .put("left", discarded)
                        .put("ml", 120)
                        .put("nextAt", FeedRules.next(at, 180));

        EventRules.validate(event);
        assertEquals(125, event.getInt("preparedMl"));
        assertEquals(consumed, FeedRules.consumed(event.getInt("preparedMl"), discarded));
        assertEquals(at + 180 * 60000L, event.getLong("nextAt"));
    }

    @Test
    public void recordTimesAreNotLimitedToThePast() throws Exception {
        long at = System.currentTimeMillis() + 86_400_000L;
        JSONObject event =
                new JSONObject()
                        .put("schema", 1)
                        .put("id", UUID.randomUUID().toString())
                        .put("created", 1)
                        .put("kind", "recorded")
                        .put("feed", UUID.randomUUID().toString())
                        .put("preparedAt", at)
                        .put("finishedAt", at)
                        .put("preparedMl", 120)
                        .put("consumed", 100)
                        .put("left", 20)
                        .put("ml", 120);

        EventRules.validate(event);
    }

    @Test
    public void preparedEventsRemainReadableForOlderData() throws Exception {
        JSONObject event =
                new JSONObject()
                        .put("schema", 1)
                        .put("id", UUID.randomUUID().toString())
                        .put("created", 1)
                        .put("kind", "prepared")
                        .put("ml", 120)
                        .put("preparedAt", 1);

        EventRules.validate(event);
    }
}
