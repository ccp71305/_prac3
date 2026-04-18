package com.inttra.mercury.booking.dynamodb;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;

/**
 * Flexible Jackson deserializer for {@link LocalDateTime} that handles both
 * ISO format (T separator) and space-separated format.
 * <p>
 * This is needed for backward compatibility:
 * <ul>
 *   <li>Old records (pre-AWS-upgrade) use ISO format: {@code "2020-04-14T10:21:53.78"}</li>
 *   <li>Records written during interim period use space format: {@code "2020-04-14 10:21:53.78"}</li>
 * </ul>
 * Both formats support variable-length fractional seconds (0-9 digits).
 * </p>
 */
public class FlexibleLocalDateTimeDeserializer extends StdDeserializer<LocalDateTime> {

    private static final DateTimeFormatter FLEXIBLE_FORMATTER = new DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ISO_LOCAL_DATE)
            .appendPattern("['T'][' ']")
            .append(DateTimeFormatter.ISO_LOCAL_TIME)
            .toFormatter();

    public FlexibleLocalDateTimeDeserializer() {
        super(LocalDateTime.class);
    }

    @Override
    public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String text = parser.getText();
        if (text == null || text.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(text, FLEXIBLE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IOException("Cannot parse LocalDateTime from: \"" + text
                    + "\". Expected ISO format (e.g. 2020-04-14T10:21:53.78) or space-separated "
                    + "(e.g. 2020-04-14 10:21:53.78)", e);
        }
    }
}
