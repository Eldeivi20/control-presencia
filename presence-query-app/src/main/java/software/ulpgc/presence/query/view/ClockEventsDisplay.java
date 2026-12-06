package software.ulpgc.presence.query.view;

import software.ulpgc.presence.client.model.ClockEvent;

import java.util.List;

public interface ClockEventsDisplay {
    void showClockEvents(List<ClockEvent> clockEvents);
}
