package com.university.service;

import com.university.dao.SectionRepository;
import com.university.dao.TimetableRepository;
import com.university.entity.Section;
import com.university.entity.Timetable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SectionService {
    
    @Autowired
    private SectionRepository sectionRepository;
    
    @Autowired
    private TimetableRepository timetableRepository;
    
    public List<Section> getAllSections() {
        return sectionRepository.findAll();
    }
    
    public Optional<Section> getSectionById(Long sectionId) {
        return sectionRepository.findById(sectionId);
    }
    
    public List<Section> getSectionsByCourse(Long courseId) {
        return sectionRepository.findByCourse_CourseId(courseId);
    }
    
    public List<Section> getSectionsByInstructor(Long instructorId) {
        return sectionRepository.findByInstructor_InstructorId(instructorId);
    }
    
    public List<Section> getSectionsBySemester(String semester, String academicYear) {
        return sectionRepository.findBySemesterAndAcademicYear(semester, academicYear);
    }
    
    @Transactional
    public Section createSection(Section section) {
        // Check uniqueness
        Optional<Section> existing = sectionRepository.findUniqueSection(
            section.getCourse().getCourseId(),
            section.getSectionCode(),
            section.getSemester(),
            section.getAcademicYear()
        );
        
        if (existing.isPresent()) {
            throw new RuntimeException("Section already exists");
        }
        
        return sectionRepository.save(section);
    }
    
    @Transactional
    public Section updateSection(Long sectionId, Section sectionDetails) {
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new RuntimeException("Section not found"));
        
        if (sectionDetails.getInstructor() != null) {
            section.setInstructor(sectionDetails.getInstructor());
        }
        if (sectionDetails.getQuota() != null) {
            section.setQuota(sectionDetails.getQuota());
        }
        if (sectionDetails.getStatus() != null) {
            section.setStatus(sectionDetails.getStatus());
        }
        
        return sectionRepository.save(section);
    }
    
    @Transactional
    public void deleteSection(Long sectionId) {
        if (!sectionRepository.existsById(sectionId)) {
            throw new RuntimeException("Section not found");
        }
        sectionRepository.deleteById(sectionId);
    }
    
    @Transactional
    public Timetable addTimetable(Long sectionId, Timetable timetable) {
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new RuntimeException("Section not found"));
        
        timetable.setSection(section);
        
        // Check for conflicts
        List<Timetable> existingTimetables = timetableRepository
            .findBySection_SectionId(sectionId);
        
        for (Timetable existing : existingTimetables) {
            if (timetable.conflictsWith(existing)) {
                throw new RuntimeException("Timetable conflict detected");
            }
        }
        
        return timetableRepository.save(timetable);
    }
    
    public List<Timetable> getSectionTimetables(Long sectionId) {
        return timetableRepository.findBySection_SectionId(sectionId);
    }
}

