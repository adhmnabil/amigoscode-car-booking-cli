package com.adhmnabil.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CsvFile {

    public static List<String> readRows(Path path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(path);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read %s".formatted(path), e);
        }

        return lines.stream()
                .skip(1)
                .filter(Predicate.not(String::isBlank))
                .map(String::trim)
                .toList();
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
