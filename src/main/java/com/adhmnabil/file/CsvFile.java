package com.adhmnabil.file;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CsvFile {

    public static List<String> readRows(String resource) {
        InputStream in = CsvFile.class.getResourceAsStream(resource);
        if (in == null) {
            throw new IllegalStateException("Could not find %s on the classpath".formatted(resource));
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return reader.lines()
                    .skip(1)
                    .filter(Predicate.not(String::isBlank))
                    .map(String::trim)
                    .toList();
        } catch (IOException | UncheckedIOException e) {
            throw new IllegalStateException("Could not read %s".formatted(resource), e);
        }
    }

    public static List<String> splitRow(String row) {
        List<String> values = new ArrayList<>();
        int start = 0;
        int comma;
        while ((comma = row.indexOf(',', start)) != -1) {
            values.add(row.substring(start, comma));
            start = comma + 1;
        }
        values.add(row.substring(start));
        return values;
    }

    public static void writeRows(Path path, String header, List<String> rows) {
        String content = Stream.concat(Stream.of(header), rows.stream())
                .map(line -> line + System.lineSeparator())
                .collect(Collectors.joining());

        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, content);
        } catch (IOException e) {
            throw new IllegalStateException("Could not write %s".formatted(path), e);
        }
    }
}
