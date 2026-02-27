package com.PGN24.tutorbooking.service;

import com.PGN24.tutorbooking.model.Tutor;
import com.PGN24.tutorbooking.dsa.BinarySearchTree;
import com.PGN24.tutorbooking.dsa.MergeSort; // Assuming this is the correct name from your DSA layer
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct; // For Spring Boot 3+

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Objects;

@Service
public class TutorService {
    private static final String TUTOR_FILE = "tutors.txt";
    private final FileService fileService;

    private List<Tutor> allTutorsList;
    private BinarySearchTree tutorBstById;

    private final Comparator<Tutor> idComparator = Comparator.comparing(Tutor::getTutorId);

    public TutorService() {
        this.fileService = new FileService();
        this.allTutorsList = new ArrayList<>();

        this.tutorBstById = new BinarySearchTree(idComparator);
    }

    @PostConstruct
    public void initializeTutorData() {
        loadTutorsFromFile();
    }

    private synchronized void loadTutorsFromFile() {
        allTutorsList.clear();
        tutorBstById.clear(); // Assuming BST has a clear method

        List<String> lines = fileService.readFile(TUTOR_FILE);
        for (String line : lines) {
            Tutor tutor = Tutor.fromString(line);
            if (tutor != null) {
                allTutorsList.add(tutor);
                tutorBstById.insert(tutor);
            }
        }
    }

    public Tutor addTutor(Tutor tutor) {
        if (tutor.getName() == null || tutor.getName().trim().isEmpty()) {
            System.err.println("Tutor creation failed: Name cannot be empty.");
            return null;
        }
        if (tutor.getTutorId() == null || tutor.getTutorId().trim().isEmpty()) {
            tutor.setTutorId("tutor-" + UUID.randomUUID().toString());
        } else {

            if (allTutorsList.stream().anyMatch(t -> t.getTutorId().equals(tutor.getTutorId()))) {
                System.err.println("Add tutor failed: Tutor ID '" + tutor.getTutorId() + "' already exists.");
                return null;
            }
        }

        fileService.appendToFile(TUTOR_FILE, tutor.toString());
        allTutorsList.add(tutor);
        tutorBstById.insert(tutor);
        return tutor;
    }

    public Optional<Tutor> findTutorByIdUsingBst(String tutorId) {
        if (tutorId == null || tutorId.trim().isEmpty()) {
            return Optional.empty();
        }

        Tutor searchKey = new Tutor();
        searchKey.setTutorId(tutorId);
        Tutor foundTutor = tutorBstById.search(searchKey);
        return Optional.ofNullable(foundTutor);
    }

    public Optional<Tutor> findTutorById(String tutorId) {
        if (tutorId == null || tutorId.trim().isEmpty()) {
            return Optional.empty();
        }
        return allTutorsList.stream()
                .filter(t -> tutorId.equals(t.getTutorId()))
                .findFirst();
    }

    public List<Tutor> getAllTutors() {
        return new ArrayList<>(allTutorsList); // Return a copy
    }

    public List<Tutor> findTutorsBySubject(String subject) {
        if (subject == null || subject.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String lowerCaseSubject = subject.toLowerCase();
        return allTutorsList.stream()
                .filter(tutor -> tutor.getSubjects().stream()
                        .anyMatch(s -> s.toLowerCase().contains(lowerCaseSubject)))
                .collect(Collectors.toList());
    }
    public List<Tutor> findTutorsByName(String nameQuery) {
        if (nameQuery == null || nameQuery.trim().isEmpty()) {
            return new ArrayList<>(); // Or return allTutorsList if an empty query should show all
        }
        String lowerCaseQuery = nameQuery.toLowerCase();
        return allTutorsList.stream()
                .filter(tutor -> tutor.getName().toLowerCase().contains(lowerCaseQuery))
                .collect(Collectors.toList());
    }


    public List<Tutor> getSortedTutors(Comparator<Tutor> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null for sorting tutors.");
        }
        List<Tutor> tutorsToSort = new ArrayList<>(allTutorsList); // Sort a copy
        MergeSort.sort(tutorsToSort, comparator);
        return tutorsToSort;
    }

    public Tutor updateTutor(String tutorId, Tutor updatedTutorDetails) {
        Optional<Tutor> existingTutorOpt = findTutorById(tutorId); // Use list search for finding the object to update
        if (existingTutorOpt.isEmpty()) {
            System.err.println("Update failed: Tutor with ID '" + tutorId + "' not found.");
            return null;
        }

        Tutor existingTutor = existingTutorOpt.get();
        String oldTutorString = existingTutor.toString();

        if (updatedTutorDetails.getName() != null && !updatedTutorDetails.getName().trim().isEmpty()) {
            existingTutor.setName(updatedTutorDetails.getName());
        }
        if (updatedTutorDetails.getSubjects() != null) {
            existingTutor.setSubjects(updatedTutorDetails.getSubjects());
        }
        existingTutor.setRating(updatedTutorDetails.getRating());
        if (updatedTutorDetails.getAvailability() != null) {
            existingTutor.setAvailability(updatedTutorDetails.getAvailability());
        }
        if (updatedTutorDetails.getQualifications() != null) {
            existingTutor.setQualifications(updatedTutorDetails.getQualifications());
        }


        fileService.updateLineInFile(TUTOR_FILE, oldTutorString, existingTutor.toString());

        loadTutorsFromFile();

        return findTutorById(tutorId).orElse(null);
    }

    public boolean deleteTutor(String tutorId) {
        Optional<Tutor> tutorOpt = findTutorById(tutorId);
        if (tutorOpt.isPresent()) {
            fileService.deleteLineFromFile(TUTOR_FILE, tutorOpt.get().toString());

            loadTutorsFromFile();
            return true;
        }
        System.err.println("Deletion failed: Tutor with ID '" + tutorId + "' not found.");
        return false;
    }
}
