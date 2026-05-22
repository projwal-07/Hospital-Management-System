package file;

import model.CsvRecord;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Generic CSV loader/saver for HMS model records.
 * Author: HMS Project Team
 * Date: 2026-05-22
 */
public class CSVHandler<T extends CsvRecord> {
    private final Path filePath;
    private final String[] header;
    private final Function<String[], T> mapper;

    /**
     * Creates a reusable CSV handler with a target file, header, and row mapper.
     */
    public CSVHandler(Path filePath, String[] header, Function<String[], T> mapper) {
        this.filePath = filePath;
        this.header = header;
        this.mapper = mapper;
    }

    /**
     * Loads all records from the CSV file.
     */
    public List<T> load() {
        ensureFile();
        List<T> records = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    records.add(mapper.apply(parseLine(line)));
                }
            }
        } catch (IOException | RuntimeException ex) {
            throw new IllegalStateException("Could not load CSV file: " + filePath, ex);
        }
        return records;
    }

    /**
     * Overwrites the CSV file with the supplied records.
     */
    public void save(List<T> records) {
        ensureDirectory();
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            writer.write(String.join(",", header));
            writer.newLine();
            for (T record : records) {
                writer.write(toLine(record.toCsvRow()));
                writer.newLine();
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save CSV file: " + filePath, ex);
        }
    }

    /**
     * Returns the configured CSV file path.
     */
    public Path getFilePath() {
        return filePath;
    }

    private void ensureFile() {
        ensureDirectory();
        if (!Files.exists(filePath)) {
            save(List.of());
        }
    }

    private void ensureDirectory() {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not create data directory.", ex);
        }
    }

    private String toLine(String[] values) {
        List<String> escaped = new ArrayList<>();
        for (String value : values) {
            String safe = value == null ? "" : value;
            if (safe.contains(",") || safe.contains("\"") || safe.contains("\n")) {
                safe = "\"" + safe.replace("\"", "\"\"") + "\"";
            }
            escaped.add(safe);
        }
        return String.join(",", escaped);
    }

    private String[] parseLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        values.add(current.toString());
        return values.toArray(new String[0]);
    }
}
