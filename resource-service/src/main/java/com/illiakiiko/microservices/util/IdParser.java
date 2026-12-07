package com.illiakiiko.microservices.util;

import com.illiakiiko.microservices.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
public class IdParser {

    private static final int MAX_CSV_LENGTH = 200;
    private static final String SINGLE_ID_ERROR =
            "Invalid value '%s' for ID. Must be a positive integer";
    private static final String CSV_ID_ERROR =
            "Invalid ID format: '%s'. Only positive integers are allowed";

    public long parseSingle(String raw) {
        return parsePositive(raw, SINGLE_ID_ERROR);
    }

    public List<Long> parseCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            throw new InvalidRequestException("CSV string must not be empty");
        }
        if (csv.length() > MAX_CSV_LENGTH) {
            throw new InvalidRequestException("CSV string is too long: received "
                    + csv.length() + " characters, maximum allowed is " + MAX_CSV_LENGTH);
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (String part : csv.split(",", -1)) {
            ids.add(parsePositive(part.trim(), CSV_ID_ERROR));
        }
        return new ArrayList<>(ids);
    }

    private long parsePositive(String raw, String messageTemplate) {
        if (raw != null && raw.matches("\\d+")) {
            try {
                long id = Long.parseLong(raw);
                if (id > 0) {
                    return id;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        throw new InvalidRequestException(String.format(messageTemplate, raw));
    }
}
