package software.ulpgc.presence.domain.model.attendance;

import software.ulpgc.presence.domain.exceptions.OverlappingJustificationException;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static software.ulpgc.presence.domain.model.RequiredValues.requirePresent;

public record IncidentJustifications(List<Justification> justifications) {
    public IncidentJustifications {
        requireEachIncidentJustifiedOnce(requirePresent(justifications, "justifications"));
        justifications = inOrderOfStart(justifications);
    }

    public static IncidentJustifications none() {
        return new IncidentJustifications(List.of());
    }

    public IncidentJustifications add(Justification justification) {
        requirePresent(justification, "new justification");
        return new IncidentJustifications(Stream.concat(justifications.stream(), Stream.of(justification)).toList());
    }

    public Incident applyTo(Incident incident) {
        return justifications.stream()
                .filter(justification -> justification.covers(incident))
                .findFirst()
                .map(justification -> incident.justifiedBecause(justification.reason()))
                .orElse(incident);
    }

    private static List<Justification> inOrderOfStart(List<Justification> justifications) {
        return justifications.stream()
                .sorted(Comparator.comparing(justification -> justification.period().start()))
                .toList();
    }

    private static void requireEachIncidentJustifiedOnce(List<Justification> justifications) {
        Optional<Justification> overlappingJustification = IntStream.range(0, justifications.size())
                .filter(index -> justifications.subList(0, index).stream().anyMatch(justifications.get(index)::overlaps))
                .mapToObj(justifications::get)
                .findFirst();
        if (overlappingJustification.isPresent()) throw new OverlappingJustificationException(overlappingJustification.get());
    }
}
