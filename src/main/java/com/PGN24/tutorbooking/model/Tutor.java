package com.PGN24.tutorbooking.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;


public class Tutor {

    private String tutorId;
    private String name;
    private List<String> subjects;
    private double rating;
    private String availability;
    private String qualifications;

    public Tutor() {
        this.subjects = new ArrayList<>();
    }

    public Tutor(String tutorId, String name, List<String> subjects, double rating, String availability, String qualifications) {
        this.tutorId = tutorId;
        this.name = name;
        this.subjects = subjects != null ? new ArrayList<>(subjects) : new ArrayList<>();
        this.rating = rating;
        this.availability = availability;
        this.qualifications = qualifications;
    }

    public String getTutorId() {
        return tutorId;
    }

    public void setTutorId(String tutorId) {
        this.tutorId = tutorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getSubjects() {
        return new ArrayList<>(subjects); // Return a copy for encapsulation
    }

    public void setSubjects(List<String> subjects) {
        this.subjects = subjects != null ? new ArrayList<>(subjects) : new ArrayList<>();
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public String getQualifications() {
        return qualifications;
    }
    public void setQualifications(String qualifications) {
        this.qualifications = qualifications;
    }

    public String getPrimarySubject() {
        if (subjects != null && !subjects.isEmpty()) {
            return subjects.get(0);
        }
        return "";
    }
    @Override
    public String toString() {
        String subjectsString = subjects.stream().collect(Collectors.joining(";"));
        return String.join(",",
                Objects.toString(tutorId, ""),
                Objects.toString(name, ""),
                Objects.toString(subjectsString, ""),
                String.valueOf(rating),
                Objects.toString(availability, ""),
                Objects.toString(qualifications, "")
        );
    }
    public static Tutor fromString(String csvLine) {
        if (csvLine == null || csvLine.isEmpty()) {
            return null;
        }
        String[] parts = csvLine.split(",", -1);
        if (parts.length == 6) {
            String tutorId = parts[0];
            String name = parts[1];
            List<String> subjectsList = new ArrayList<>();
            if (parts[2] != null && !parts[2].isEmpty()) {
                subjectsList.addAll(Arrays.asList(parts[2].split(";")));
            }
            double rating = 0.0;
            try {
                rating = Double.parseDouble(parts[3]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid rating format for tutor " + name + ": " + parts[3]);
            }
            String availability = parts[4];
            String qualifications = parts[5];
            return new Tutor(tutorId, name, subjectsList, rating, availability, qualifications);
        }
        System.err.println("Invalid tutor CSV line: " + csvLine + " (Expected 6 parts, got " + parts.length + ")");
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tutor tutor = (Tutor) o;
        return Objects.equals(tutorId, tutor.tutorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tutorId);
    }
}