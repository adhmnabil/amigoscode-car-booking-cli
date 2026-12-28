package com.adhmnabil.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CsvFile {

    public static String[] readRows(Path path) {
        String content;
        try {
            content = Files.readString(path);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read %s".formatted(path), e);
        }

        String[] lines = content.split("\\R");
        int count = 0;
        for (int i = 1; i < lines.length; i++) {
            if (!lines[i].isBlank()) {
                count++;
            }
        }

        String[] rows = new String[count];
        int index = 0;
        for (int i = 1; i < lines.length; i++) {
            if (!lines[i].isBlank()) {
                rows[index++] = lines[i].trim();
            }
        }
        return rows;
    }

    public static void writeRows(Path path, String header, String[] rows) {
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
