package software.ulpgc.presence.admin.view;

import software.ulpgc.presence.client.model.Employee;
import software.ulpgc.presence.client.model.IncidentType;
import software.ulpgc.presence.desktop.view.SpanishTexts;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

public record ScopeOption<T>(Optional<T> value, String label) {
    public static List<ScopeOption<String>> workCentersOf(List<Employee> employees) {
        List<String> workCenters = employees.stream().map(Employee::workCenter).distinct().sorted().toList();
        return everyOneOr(SpanishTexts.EVERY_WORK_CENTER, workCenters, Function.identity());
    }

    public static List<ScopeOption<IncidentType>> incidentTypes() {
        return everyOneOr(SpanishTexts.EVERY_INCIDENT, List.of(IncidentType.values()), SpanishTexts::incidentTypeOf);
    }

    private static <T> List<ScopeOption<T>> everyOneOr(String everyOneLabel, List<T> values, Function<T, String> labelOf) {
        Stream<ScopeOption<T>> everyOne = Stream.of(new ScopeOption<>(Optional.empty(), everyOneLabel));
        Stream<ScopeOption<T>> eachOne = values.stream().map(value -> new ScopeOption<>(Optional.of(value), labelOf.apply(value)));
        return Stream.concat(everyOne, eachOne).toList();
    }
}
