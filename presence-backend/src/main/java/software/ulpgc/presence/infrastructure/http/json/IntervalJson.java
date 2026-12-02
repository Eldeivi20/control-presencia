package software.ulpgc.presence.infrastructure.http.json;

import software.ulpgc.presence.domain.model.time.TimeInterval;
import software.ulpgc.presence.infrastructure.http.HttpValues;

public record IntervalJson(String start, String end) {
    public static IntervalJson from(TimeInterval interval) {
        return new IntervalJson(HttpValues.text(interval.start()), HttpValues.text(interval.end()));
    }
}
