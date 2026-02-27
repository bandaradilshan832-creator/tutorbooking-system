package com.PGN24.tutorbooking.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

public class Student {
    private String studentId;
    private String name;
    private List<String> preferredSubjects;
    private String availability;
    private String learningPreference;
    protected String studentTypeIdentifier; // New field for identifying student type

    public Student() {
        this.preferredSubjects = new ArrayList<>();
        this.studentTypeIdentifier = "REGULAR"; // Default to REGULAR if no type is specified
    }

    public Student(String studentId, String name, List<String> preferredSubjects, String availability, String learningPreference) {
        this();
        this.studentId = studentId;
        this.name = name;
        this.preferredSubjects = preferredSubjects != null ? new ArrayList<>(preferredSubjects) : new ArrayList<>();
        this.availability = availability;
        this.learningPreference = learningPreference;

    }

    protected Student(String studentId, String name, List<String> preferredSubjects, String availability, String learningPreference, String studentTypeIdentifier) {
        this.studentId = studentId;
        this.name = name;
        this.preferredSubjects = preferredSubjects != null ? new ArrayList<>(preferredSubjects) : new ArrayList<>();
        this.availability = availability;
        this.learningPreference = learningPreference;
        this.studentTypeIdentifier = studentTypeIdentifier;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<String> getPreferredSubjects() { return new ArrayList<>(preferredSubjects); }
    public void setPreferredSubjects(List<String> preferredSubjects) { this.preferredSubjects = preferredSubjects != null ? new ArrayList<>(preferredSubjects) : new ArrayList<>(); }
    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
    public String getLearningPreference() { return learningPreference; }
    public void setLearningPreference(String learningPreference) { this.learningPreference = learningPreference; }

    public String getStudentTypeIdentifier() {
        return studentTypeIdentifier;
    }

    protected void setStudentTypeIdentifier(String studentTypeIdentifier) {
        this.studentTypeIdentifier = studentTypeIdentifier;
    }

    @Override
    public String toString() {
        String subjectsString = preferredSubjects.stream().collect(Collectors.joining(";"));
        return String.join(",",
                Objects.toString(studentId, ""),
                Objects.toString(name, ""),
                Objects.toString(subjectsString, ""),
                Objects.toString(availability, ""),
                Objects.toString(learningPreference, ""),
                Objects.toString(studentTypeIdentifier, "REGULAR")
        );
    }

    public static Student fromString(String csvLine) {
        if (csvLine == null || csvLine.isEmpty()) {
            return null;
        }
        String[] parts = csvLine.split(",", -1);

        if (parts.length >= 5) {
            String studentId = parts[0];
            String name = parts[1];
            List<String> preferredSubjects = new ArrayList<>();
            if (parts[2] != null && !parts[2].isEmpty()) {
                preferredSubjects.addAll(Arrays.asList(parts[2].split(";")));
            }
            String availability = parts[3];
            String learningPreference = parts[4];
            String type = (parts.length > 5 && parts[5] != null && !parts[5].isEmpty()) ? parts[5] : "REGULAR";

            Student student = new Student(studentId, name, preferredSubjects, availability, learningPreference);
            student.setStudentTypeIdentifier(type);
            return student;

        }
        System.err.println("Invalid student CSV line: " + csvLine + " (Expected at least 5 parts, got " + parts.length + ")");
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return Objects.equals(studentId, student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    // Optional: Add a method that subclasses can override for polymorphic behavior
    public String getMembershipType() {
        return "Regular Member"; // Default implementation
    }
}