package software.ulpgc.presence.infrastructure.http;

import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.ulpgc.presence.application.exceptions.AlreadyExistsException;
import software.ulpgc.presence.application.exceptions.NotFoundException;
import software.ulpgc.presence.domain.exceptions.DateOutsideAssignmentPeriodException;
import software.ulpgc.presence.domain.exceptions.DomainException;
import software.ulpgc.presence.domain.exceptions.HolidayAlreadyDeclaredException;
import software.ulpgc.presence.domain.exceptions.InvalidClockEventException;
import software.ulpgc.presence.domain.exceptions.OverlappingAssignmentException;
import software.ulpgc.presence.domain.exceptions.OverlappingJustificationException;
import software.ulpgc.presence.domain.exceptions.ScheduleNotAssignedException;
import software.ulpgc.presence.infrastructure.http.json.ErrorJson;

import java.util.Locale;

class ErrorResponses {
    private static final Logger LOGGER = LoggerFactory.getLogger(ErrorResponses.class);
    private static final int BAD_REQUEST = 400;
    private static final int NOT_FOUND = 404;
    private static final int CONFLICT = 409;
    private static final int UNPROCESSABLE = 422;
    private static final int INTERNAL_ERROR = 500;

    private final JsonReplier replier;

    ErrorResponses(JsonReplier replier) {
        this.replier = replier;
    }

    void registerIn(RoutesConfig routes) {
        replyWith(routes, InvalidRequestException.class, BAD_REQUEST);
        replyWith(routes, DomainException.class, BAD_REQUEST);
        replyWith(routes, InvalidClockEventException.class, CONFLICT);
        replyWith(routes, OverlappingAssignmentException.class, CONFLICT);
        replyWith(routes, HolidayAlreadyDeclaredException.class, CONFLICT);
        replyWith(routes, OverlappingJustificationException.class, CONFLICT);
        replyWith(routes, ScheduleNotAssignedException.class, UNPROCESSABLE);
        replyWith(routes, DateOutsideAssignmentPeriodException.class, UNPROCESSABLE);
        replyWith(routes, NotFoundException.class, NOT_FOUND);
        replyWith(routes, AlreadyExistsException.class, CONFLICT);
        routes.exception(HttpResponseException.class, (exception, context) -> reply(context, exception.getStatus(), exception));
        routes.exception(Exception.class, this::replyToUnexpected);
    }

    static String errorCodeOf(Exception exception) {
        String name = exception.getClass().getSimpleName().replaceFirst("Exception$", "");
        return name.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase(Locale.ROOT);
    }

    private <E extends Exception> void replyWith(RoutesConfig routes, Class<E> type, int status) {
        routes.exception(type, (exception, context) -> reply(context, status, exception));
    }

    private void reply(Context context, int status, Exception exception) {
        replier.reply(context, status, new ErrorJson(errorCodeOf(exception), exception.getMessage()));
    }

    private void replyToUnexpected(Exception exception, Context context) {
        LOGGER.error("Unexpected error while handling {} {}", context.method(), context.path(), exception);
        replier.reply(context, INTERNAL_ERROR, new ErrorJson("INTERNAL_ERROR", "Unexpected error, see the backend log for details"));
    }
}
