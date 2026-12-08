package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Assignment;
import software.ulpgc.presence.client.model.Schedule;

import java.util.List;

public interface AssignmentsDisplay {
    void showAssignments(List<Assignment> assignments, List<Schedule> schedules);
}
