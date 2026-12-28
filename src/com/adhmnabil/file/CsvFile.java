package com.adhmnabil.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvFile {

    public static List<String> readRows(Path path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(path);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read %s".formatted(path), e);
        }

        List<String> rows = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (!line.isBlank()) {
                rows.add(line.trim());
            }
        }
        return rows;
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
        StringBuilder content = new StringBuilder(header).append(System.lineSeparator());
        for (String row : rows) {
            content.append(row).append(System.lineSeparator());
        }

        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, content.toString());
        } catch (IOException e) {
            throw new IllegalStateException("Could not write %s".formatted(path), e);
        }
    }
}
