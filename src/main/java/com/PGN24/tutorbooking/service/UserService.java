package com.PGN24.tutorbooking.service;

import com.PGN24.tutorbooking.model.RegularStudent;
import com.PGN24.tutorbooking.model.Student; // Import Student model
import com.PGN24.tutorbooking.model.User;
import org.springframework.beans.factory.annotation.Autowired; // For constructor injection
import org.springframework.stereotype.Service;

import java.util.ArrayList; // For empty lists for student
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Objects;

@Service
public class UserService {
    private static final String USER_FILE = "users.txt";
    private final FileService fileService;
    private final StudentService studentService; // Inject StudentService

    @Autowired // Spring will inject StudentService here
    public UserService(StudentService studentService) {
        this.fileService = new FileService();
        this.studentService = studentService;
    }

    public User registerUser(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            System.err.println("Registration failed: Username cannot be empty.");
            return null;
        }
        if (getUserByUsername(user.getUsername()).isPresent()) {
            System.err.println("Registration failed: Username '" + user.getUsername() + "' already exists.");
            return null;
        }

        if (user.getUserId() == null || user.getUserId().trim().isEmpty()) {
            user.setUserId("user-" + UUID.randomUUID().toString());
        }

        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("STUDENT"); // Default role
        }

        fileService.appendToFile(USER_FILE, user.toString());
        System.out.println("User registered: " + user.getUsername() + " with role " + user.getRole());

        if ("STUDENT".equalsIgnoreCase(user.getRole())) {
            System.out.println("Attempting to create student profile for user: " + user.getUsername());

            Student newStudentProfile = new RegularStudent();

            newStudentProfile.setStudentId(user.getUserId());
            newStudentProfile.setName(user.getUsername());
            newStudentProfile.setPreferredSubjects(new ArrayList<>());
            newStudentProfile.setAvailability("");
            newStudentProfile.setLearningPreference("");


            Student createdStudentProfile = studentService.createStudent(newStudentProfile); // Pass the specific type
            if (createdStudentProfile != null) {
                System.out.println("Student profile created successfully for: " + user.getUsername() + " with studentId: " + createdStudentProfile.getStudentId() + " and Type: " + createdStudentProfile.getStudentTypeIdentifier());
            } else {
                System.err.println("Failed to create student profile for user: " + user.getUsername());
            }
        }
        return user;
    }

    public Optional<User> getUserByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return fileService.readFile(USER_FILE).stream()
                .map(User::fromString)
                .filter(Objects::nonNull)
                .filter(u -> username.equals(u.getUsername()))
                .findFirst();
    }

    public Optional<User> getUserById(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return Optional.empty();
        }
        return fileService.readFile(USER_FILE).stream()
                .map(User::fromString)
                .filter(Objects::nonNull)
                .filter(u -> userId.equals(u.getUserId()))
                .findFirst();
    }

    public List<User> getAllUsers() {
        return fileService.readFile(USER_FILE).stream()
                .map(User::fromString)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public User updateUser(String userId, User updatedUserDetails) {
        Optional<User> existingUserOpt = getUserById(userId);
        if (existingUserOpt.isEmpty()) {
            System.err.println("Update failed: User with ID '" + userId + "' not found.");
            return null;
        }

        User existingUser = existingUserOpt.get();
        String oldUserString = existingUser.toString();

        if (updatedUserDetails.getPassword() != null && !updatedUserDetails.getPassword().isEmpty()) {
            existingUser.setPassword(updatedUserDetails.getPassword());
        }
        if (updatedUserDetails.getEmail() != null) {
            existingUser.setEmail(updatedUserDetails.getEmail());
        }
        if (updatedUserDetails.getContactNumber() != null) {
            existingUser.setContactNumber(updatedUserDetails.getContactNumber());
        }
        if (updatedUserDetails.getRole() != null && !updatedUserDetails.getRole().trim().isEmpty()) {

            existingUser.setRole(updatedUserDetails.getRole());
        }

        fileService.updateLineInFile(USER_FILE, oldUserString, existingUser.toString());

        if ("STUDENT".equalsIgnoreCase(existingUser.getRole())) {
            Optional<Student> studentOpt = studentService.getStudentById(existingUser.getUserId());
            if (studentOpt.isPresent()) {
                Student studentToUpdate = studentOpt.get();
                boolean studentNeedsUpdate = false;

            } else {

                System.out.println("User role updated to STUDENT, creating student profile for: " + existingUser.getUsername());
                Student newStudent = new Student();
                newStudent.setStudentId(existingUser.getUserId());
                newStudent.setName(existingUser.getUsername());
                newStudent.setPreferredSubjects(new ArrayList<>());
                newStudent.setAvailability("");
                newStudent.setLearningPreference("");
                studentService.createStudent(newStudent);
            }
        }


        return existingUser;
    }

    public boolean deleteUser(String userId) {
        Optional<User> userOpt = getUserById(userId);
        if (userOpt.isPresent()) {
            User userToDelete = userOpt.get();
            fileService.deleteLineFromFile(USER_FILE, userToDelete.toString());

            if ("STUDENT".equalsIgnoreCase(userToDelete.getRole())) {
                boolean studentProfileDeleted = studentService.deleteStudent(userToDelete.getUserId());
                if (studentProfileDeleted) {
                    System.out.println("Student profile deleted for user: " + userToDelete.getUsername());
                } else {
                    System.err.println("Could not find or delete student profile for user: " + userToDelete.getUsername());
                }
            }
            return true;
        }
        System.err.println("Deletion failed: User with ID '" + userId + "' not found.");
        return false;
    }
}

