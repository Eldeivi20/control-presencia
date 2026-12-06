package software.ulpgc.presence.query.view;

import software.ulpgc.presence.desktop.view.Tone;

import java.util.List;

public record ResultRow(List<String> cells, Tone tone) {
}
