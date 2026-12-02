package software.ulpgc.presence.infrastructure.http;

import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import software.ulpgc.presence.domain.model.employee.Employee;
import software.ulpgc.presence.domain.model.schedule.Schedule;
import software.ulpgc.presence.domain.model.schedule.ScheduleAssignment;
import software.ulpgc.presence.infrastructure.http.json.AssignmentJson;
import software.ulpgc.presence.infrastructure.http.json.AssignmentRequestJson;
import software.ulpgc.presence.infrastructure.http.json.EmployeeJson;
import software.ulpgc.presence.infrastructure.http.json.JsonCodec;
import software.ulpgc.presence.infrastructure.http.json.ScheduleJson;
import software.ulpgc.presence.infrastructure.wiring.PresenceUseCases;

import static software.ulpgc.presence.infrastructure.http.RequestParameters.employeeIdOf;

class AdministrationRoutes implements RouteGroup {
    private final PresenceUseCases useCases;
    private final JsonCodec json;
    private final JsonReplier replier;

    AdministrationRoutes(PresenceUseCases useCases, JsonCodec json, JsonReplier replier) {
        this.useCases = useCases;
        this.json = json;
        this.replier = replier;
    }

    @Override
    public void registerIn(RoutesConfig routes) {
        routes.get("/api/employees", this::listEmployees);
        routes.post("/api/employees", this::registerEmployee);
        routes.get("/api/schedules", this::listSchedules);
        routes.post("/api/schedules", this::defineSchedule);
        routes.get("/api/employees/{employeeId}/assignments", this::listAssignments);
        routes.post("/api/employees/{employeeId}/assignments", this::assignSchedule);
    }

    private void listEmployees(Context context) {
        replier.ok(context, useCases.listEmployees().listEmployees().stream().map(EmployeeJson::from).toList());
    }

    private void registerEmployee(Context context) {
        Employee employee = json.fromJson(context.body(), EmployeeJson.class).toEmployee();
        replier.created(context, EmployeeJson.from(useCases.registerEmployee().register(employee)));
    }

    private void listSchedules(Context context) {
        replier.ok(context, useCases.listSchedules().listSchedules().stream().map(ScheduleJson::from).toList());
    }

    private void defineSchedule(Context context) {
        Schedule schedule = json.fromJson(context.body(), ScheduleJson.class).toSchedule();
        replier.created(context, ScheduleJson.from(useCases.defineSchedule().define(schedule)));
    }

    private void listAssignments(Context context) {
        replier.ok(context, useCases.listAssignments().assignmentsOf(employeeIdOf(context)).stream().map(AssignmentJson::from).toList());
    }

    private void assignSchedule(Context context) {
        ScheduleAssignment assignment = json.fromJson(context.body(), AssignmentRequestJson.class).toAssignmentOf(employeeIdOf(context));
        replier.created(context, AssignmentJson.from(useCases.assignSchedule().assign(assignment)));
    }
}
