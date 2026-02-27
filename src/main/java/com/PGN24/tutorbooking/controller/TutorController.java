package com.PGN24.tutorbooking.controller;

import com.PGN24.tutorbooking.model.Tutor;
import com.PGN24.tutorbooking.service.TutorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tutors")
public class TutorController {

    private final TutorService tutorService;

    @Autowired
    public TutorController(TutorService tutorService) {
        this.tutorService = tutorService;
    }

    @PostMapping
    public ResponseEntity<Tutor> addTutor(@RequestBody Tutor tutor) {
        if (tutor.getName() == null || tutor.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Tutor addedTutor = tutorService.addTutor(tutor);
        if (addedTutor != null) {
            return ResponseEntity.status(HttpStatus.CREATED).body(addedTutor);
        }

        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @GetMapping("/{tutorId}")
    public ResponseEntity<Tutor> getTutorById(@PathVariable String tutorId) {

        Optional<Tutor> tutorOpt = tutorService.findTutorById(tutorId);
        return tutorOpt.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    @GetMapping
    public ResponseEntity<List<Tutor>> getAllTutors() {
        List<Tutor> tutors = tutorService.getAllTutors();
        return ResponseEntity.ok(tutors);
    }


    @GetMapping("/search/subject")
    public ResponseEntity<List<Tutor>> findTutorsBySubject(@RequestParam String subject) {
        List<Tutor> tutors = tutorService.findTutorsBySubject(subject);
        return ResponseEntity.ok(tutors);
    }


    @GetMapping("/search/name")
    public ResponseEntity<List<Tutor>> findTutorsByName(@RequestParam("name") String nameQuery) {
        List<Tutor> tutors = tutorService.findTutorsByName(nameQuery);
        return ResponseEntity.ok(tutors);
    }

    @GetMapping("/sorted")
    public ResponseEntity<List<Tutor>> getSortedTutors(
            @RequestParam String by,
            @RequestParam(required = false, defaultValue = "asc") String order) {

        Comparator<Tutor> comparator;
        switch (by.toLowerCase()) {
            case "name":
                comparator = Comparator.comparing(Tutor::getName);
                break;
            case "rating":
                comparator = Comparator.comparingDouble(Tutor::getRating);
                break;
            case "subject": // Sorts by primary subject (first in list)
                comparator = Comparator.comparing(Tutor::getPrimarySubject);
                break;
            default:
                return ResponseEntity.badRequest().build(); // Invalid sort criteria
        }

        if ("desc".equalsIgnoreCase(order)) {
            comparator = comparator.reversed();
        }

        List<Tutor> sortedTutors = tutorService.getSortedTutors(comparator);
        return ResponseEntity.ok(sortedTutors);
    }

    @PutMapping("/{tutorId}")
    public ResponseEntity<Tutor> updateTutor(@PathVariable String tutorId, @RequestBody Tutor tutorDetails) {
        Tutor updatedTutor = tutorService.updateTutor(tutorId, tutorDetails);
        if (updatedTutor != null) {
            return ResponseEntity.ok(updatedTutor);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{tutorId}")
    public ResponseEntity<Void> deleteTutor(@PathVariable String tutorId) {
        boolean deleted = tutorService.deleteTutor(tutorId);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
