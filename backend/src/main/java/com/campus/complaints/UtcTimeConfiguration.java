package com.campus.complaints;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.TimeZone;

@Configuration
public class UtcTimeConfiguration {

    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter IST_CSV_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'IST'");

    static {
        enforceUtcDefault();
    }

    public static void enforceUtcDefault() {
        TimeZone.setDefault(TimeZone.getTimeZone(ZoneOffset.UTC));
    }

    public static LocalDate istToday() {
        return LocalDate.now(IST_ZONE);
    }

    public static String formatUtcIso(LocalDateTime utcValue) {
        return utcValue == null ? "" : utcValue.toInstant(ZoneOffset.UTC).toString();
    }

    public static String formatIstDisplay(LocalDateTime utcValue) {
        return utcValue == null
                ? ""
                : utcValue.atOffset(ZoneOffset.UTC).atZoneSameInstant(IST_ZONE).format(IST_CSV_FORMAT);
    }

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer utcLocalDateTimeCustomizer() {
        return builder -> builder
                .timeZone(TimeZone.getTimeZone(ZoneOffset.UTC))
                .serializerByType(LocalDateTime.class, new UtcLocalDateTimeSerializer())
                .deserializerByType(LocalDateTime.class, new UtcLocalDateTimeDeserializer());
    }

    static final class UtcLocalDateTimeSerializer extends JsonSerializer<LocalDateTime> {
        @Override
        public void serialize(LocalDateTime value, JsonGenerator generator, SerializerProvider serializers)
                throws IOException {
            if (value == null) {
                generator.writeNull();
                return;
            }
            generator.writeString(value.toInstant(ZoneOffset.UTC).toString());
        }
    }

    static final class UtcLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {
        @Override
        public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            String raw = parser.getValueAsString();
            if (raw == null || raw.isBlank()) {
                return null;
            }
            String trimmed = raw.trim();
            try {
                return OffsetDateTime.parse(trimmed).withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
            } catch (DateTimeParseException ignored) {
                return LocalDateTime.parse(trimmed);
            }
        }
    }
}

