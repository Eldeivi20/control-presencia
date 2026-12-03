package software.ulpgc.presence.client.http;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

final class ClientJson {
    private ClientJson() {
    }

    static Gson gson() {
        return new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new TextAdapter<>(LocalDate::parse, LocalDate::toString).nullSafe())
                .registerTypeAdapter(LocalTime.class, new TextAdapter<>(LocalTime::parse, LocalTime::toString).nullSafe())
                .registerTypeAdapter(LocalDateTime.class,
                        new TextAdapter<>(LocalDateTime::parse, DateTimeFormatter.ISO_LOCAL_DATE_TIME::format).nullSafe())
                .disableHtmlEscaping()
                .create();
    }
}
