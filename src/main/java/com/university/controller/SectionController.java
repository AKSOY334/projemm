package com.university.controller;

import com.university.dto.ApiResponse;
import com.university.entity.Section;
import com.university.entity.Timetable;
import com.university.service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/sections")
@CrossOrigin(origins = "*")
public class SectionController {
    
    @Autowired
    private SectionService sectionService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Section>>> getAllSections() {
        List<Section> sections = sectionService.getAllSections();
        return ResponseEntity.ok(ApiResponse.success(sections));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Section>> getSectionById(@PathVariable Long id) {
        Optional<Section> section = sectionService.getSectionById(id);
        if (section.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success(section.get()));
        }
        return ResponseEntity.badRequest()
            .body(ApiResponse.error("Section not found"));
    }
    
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<Section>>> getSectionsByCourse(@PathVariable Long courseId) {
        List<Section> sections = sectionService.getSectionsByCourse(courseId);
        return ResponseEntity.ok(ApiResponse.success(sections));
    }
    
    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<ApiResponse<List<Section>>> getSectionsByInstructor(@PathVariable Long instructorId) {
        List<Section> sections = sectionService.getSectionsByInstructor(instructorId);
        return ResponseEntity.ok(ApiResponse.success(sections));
    }
    
    @GetMapping("/semester")
    public ResponseEntity<ApiResponse<List<Section>>> getSectionsBySemester(
            @RequestParam String semester,
            @RequestParam String academicYear) {
        List<Section> sections = sectionService.getSectionsBySemester(semester, academicYear);
        return ResponseEntity.ok(ApiResponse.success(sections));
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<Section>> createSection(@RequestBody Section section) {
        try {
            Section created = sectionService.createSection(section);
            return ResponseEntity.ok(ApiResponse.success("Section created successfully", created));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Section>> updateSection(@PathVariable Long id, @RequestBody Section section) {
        try {
            Section updated = sectionService.updateSection(id, section);
            return ResponseEntity.ok(ApiResponse.success("Section updated successfully", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSection(@PathVariable Long id) {
        try {
            sectionService.deleteSection(id);
            return ResponseEntity.ok(ApiResponse.success("Section deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/{sectionId}/timetable")
    public ResponseEntity<ApiResponse<Timetable>> addTimetable(
            @PathVariable Long sectionId,
            @RequestBody Timetable timetable) {
        try {
            Timetable created = sectionService.addTimetable(sectionId, timetable);
            return ResponseEntity.ok(ApiResponse.success("Timetable added successfully", created));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/{sectionId}/timetables")
    public ResponseEntity<ApiResponse<List<Timetable>>> getSectionTimetables(@PathVariable Long sectionId) {
        List<Timetable> timetables = sectionService.getSectionTimetables(sectionId);
        return ResponseEntity.ok(ApiResponse.success(timetables));
    }
}

