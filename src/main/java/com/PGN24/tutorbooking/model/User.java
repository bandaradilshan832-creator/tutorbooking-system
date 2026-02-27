package com.PGN24.tutorbooking.model;

import java.util.Objects;

public class User {
    // Private attributes to encapsulate user data
    private String userId;
    private String username;
    private String password;
    private String email;
    private String contactNumber;
    private String role;

    public User() {
    }

    public User(String userId, String username, String password, String email, String contactNumber, String role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.contactNumber = contactNumber;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return String.join(",",
                Objects.toString(userId, ""),
                Objects.toString(username, ""),
                Objects.toString(password, ""), // Be cautious with storing plain passwords
                Objects.toString(email, ""),
                Objects.toString(contactNumber, ""),
                Objects.toString(role, "")
        );
    }

    public static User fromString(String csvLine) {
        if (csvLine == null || csvLine.isEmpty()) {
            return null;
        }
        String[] parts = csvLine.split(",", -1);
        if (parts.length == 6) {
            return new User(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
        }
        System.err.println("Invalid user CSV line: " + csvLine + " (Expected 6 parts, got " + parts.length + ")");
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(userId, user.userId) &&
                Objects.equals(username, user.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, username);
    }
}
