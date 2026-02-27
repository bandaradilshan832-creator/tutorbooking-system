package com.PGN24.tutorbooking.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FileService {

    private static final String DATA_DIR = "data/";

    static {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {

            System.err.println("FATAL: Could not create data directory: " + DATA_DIR + ". Error: " + e.getMessage());

        }
    }

    private String getFilePath(String fileName) {
        return DATA_DIR + fileName;
    }

    public List<String> readFile(String fileName) {
        List<String> lines = new ArrayList<>();
        Path filePath = Paths.get(getFilePath(fileName));

        if (!Files.exists(filePath)) {
            System.err.println("Warning: File not found for reading: " + filePath);
            return lines;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath.toFile()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading file " + fileName + ": " + e.getMessage());
        }
        return lines;
    }

    public void writeFile(String fileName, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getFilePath(fileName), false))) { // false to overwrite
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to file " + fileName + ": " + e.getMessage());
        }
    }

    public void appendToFile(String fileName, String line) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getFilePath(fileName), true))) { // true to append
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error appending to file " + fileName + ": " + e.getMessage());
        }
    }

    public void deleteLineFromFile(String fileName, String lineContentToDelete) {
        Path path = Paths.get(getFilePath(fileName));
        if (!Files.exists(path)) {
            System.err.println("Warning: File not found for deleting line: " + path);
            return;
        }
        try {
            List<String> lines = Files.readAllLines(path);
            List<String> updatedLines = lines.stream()
                    .filter(line -> !line.equals(lineContentToDelete))
                    .collect(Collectors.toList());
            if (updatedLines.size() != lines.size()) {
                Files.write(path, updatedLines, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("Error deleting line from file " + fileName + ": " + e.getMessage());
        }
    }

    public void updateLineInFile(String fileName, String oldLineContent, String newLineContent) {
        Path path = Paths.get(getFilePath(fileName));
        if (!Files.exists(path)) {
            System.err.println("Warning: File not found for updating line: " + path);
            return;
        }
        try {
            List<String> lines = Files.readAllLines(path);
            List<String> updatedLines = new ArrayList<>();
            boolean updated = false;
            for (String line : lines) {
                if (!updated && line.equals(oldLineContent)) {
                    updatedLines.add(newLineContent);
                    updated = true;
                } else {
                    updatedLines.add(line);
                }
            }
            if (updated) {
                Files.write(path, updatedLines, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
            } else {
                System.err.println("Line to update not found in " + fileName + ": '" + oldLineContent + "'");
            }
        } catch (IOException e) {
            System.err.println("Error updating line in file " + fileName + ": " + e.getMessage());
        }
    }
}