package software.ulpgc.presence.infrastructure.http;

import io.javalin.http.Context;
import software.ulpgc.presence.domain.model.employee.EmployeeId;
import software.ulpgc.presence.domain.model.time.DateRange;

import java.time.LocalDate;

final class RequestParameters {
    static final String EMPLOYEE_ID = "employeeId";

    private RequestParameters() {
    }

    static EmployeeId employeeIdOf(Context context) {
        return new EmployeeId(context.pathParam(EMPLOYEE_ID));
    }

    static LocalDate dateOf(Context context, String parameter) {
        return HttpValues.date(context.queryParam(parameter), "query parameter " + parameter);
    }

    static DateRange periodOf(Context context) {
        return new DateRange(dateOf(context, "from"), dateOf(context, "to"));
    }
}
