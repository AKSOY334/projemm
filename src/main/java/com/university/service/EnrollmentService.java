package com.university.service;

import com.university.dao.*;
import com.university.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EnrollmentService {
    
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private SectionRepository sectionRepository;
    
    @Autowired
    private TimetableRepository timetableRepository;
    
    @Autowired
    private WaitlistRepository waitlistRepository;
    
    @Autowired
    private CoursePrerequisiteRepository coursePrerequisiteRepository;
    
    public List<Enrollment> getStudentEnrollments(Long studentId) {
        return enrollmentRepository.findByStudent_StudentId(studentId);
    }
    
    public List<Enrollment> getSectionEnrollments(Long sectionId) {
        return enrollmentRepository.findBySection_SectionId(sectionId);
    }
    
    @Transactional
    public Enrollment enrollStudent(Long studentId, Long sectionId) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new RuntimeException("Section not found"));
        
        // Check if already enrolled
        if (enrollmentRepository.findByStudent_StudentIdAndSection_SectionId(studentId, sectionId).isPresent()) {
            throw new RuntimeException("Student is already enrolled in this section");
        }
        
        // Check prerequisites
        if (!checkPrerequisites(studentId, section.getCourse().getCourseId())) {
            throw new RuntimeException("Prerequisites not met");
        }
        
        // Check time conflicts
        if (hasTimeConflict(studentId, sectionId)) {
            throw new RuntimeException("Time conflict with existing enrollments");
        }
        
        // Check quota
        if (section.isFull()) {
            // Add to waitlist
            return addToWaitlist(studentId, sectionId);
        }
        
        // Enroll student
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setSection(section);
        enrollment.setStatus(Enrollment.EnrollmentStatus.ENROLLED);
        
        Enrollment saved = enrollmentRepository.save(enrollment);
        
        // Update section enrolled count
        section.setEnrolledCount(section.getEnrolledCount() + 1);
        sectionRepository.save(section);
        
        return saved;
    }
    
    @Transactional
    public void dropEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));
        
        Section section = enrollment.getSection();
        
        enrollmentRepository.delete(enrollment);
        
        // Update section enrolled count
        section.setEnrolledCount(Math.max(0, section.getEnrolledCount() - 1));
        sectionRepository.save(section);
        
        // Process waitlist
        processWaitlist(section.getSectionId());
    }
    
    private boolean checkPrerequisites(Long studentId, Long courseId) {
        List<CoursePrerequisite> prerequisites = coursePrerequisiteRepository
            .findByCourse_CourseId(courseId);
        
        if (prerequisites.isEmpty()) {
            return true;
        }
        
        List<Long> prerequisiteCourseIds = prerequisites.stream()
            .map(p -> p.getPrerequisiteCourse().getCourseId())
            .collect(Collectors.toList());
        
        List<Enrollment> completedCourses = enrollmentRepository
            .findActiveEnrollmentsByStudent(studentId)
            .stream()
            .filter(e -> prerequisiteCourseIds.contains(e.getSection().getCourse().getCourseId()))
            .filter(e -> e.getGrade() != null && !isFailingGrade(e.getGrade()))
            .collect(Collectors.toList());
        
        return completedCourses.size() == prerequisites.size();
    }
    
    private boolean isFailingGrade(String grade) {
        return grade.equals("F") || grade.equals("FF") || grade.equals("FD");
    }
    
    private boolean hasTimeConflict(Long studentId, Long sectionId) {
        List<Enrollment> activeEnrollments = enrollmentRepository
            .findActiveEnrollmentsByStudent(studentId);
        
        List<Timetable> newSectionTimetables = timetableRepository
            .findBySection_SectionId(sectionId);
        
        for (Enrollment enrollment : activeEnrollments) {
            List<Timetable> existingTimetables = timetableRepository
                .findBySection_SectionId(enrollment.getSection().getSectionId());
            
            for (Timetable newTimetable : newSectionTimetables) {
                for (Timetable existingTimetable : existingTimetables) {
                    if (newTimetable.conflictsWith(existingTimetable)) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
    
    private Enrollment addToWaitlist(Long studentId, Long sectionId) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new RuntimeException("Section not found"));
        
        // Check if already in waitlist
        if (waitlistRepository.findByStudent_StudentIdAndSection_SectionId(studentId, sectionId).isPresent()) {
            throw new RuntimeException("Student is already in waitlist");
        }
        
        // Get next position
        Integer maxPosition = waitlistRepository.findMaxPositionBySectionId(sectionId);
        int nextPosition = (maxPosition == null) ? 1 : maxPosition + 1;
        
        Waitlist waitlist = new Waitlist();
        waitlist.setStudent(student);
        waitlist.setSection(section);
        waitlist.setPosition(nextPosition);
        waitlistRepository.save(waitlist);
        
        // Create enrollment with WAITLISTED status
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setSection(section);
        enrollment.setStatus(Enrollment.EnrollmentStatus.WAITLISTED);
        
        return enrollmentRepository.save(enrollment);
    }
    
    @Transactional
    private void processWaitlist(Long sectionId) {
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new RuntimeException("Section not found"));
        
        if (section.isFull()) {
            return;
        }
        
        List<Waitlist> waitlist = waitlistRepository
            .findAllBySectionOrderedByPosition(sectionId);
        
        for (Waitlist w : waitlist) {
            if (section.isFull()) {
                break;
            }
            
            // Check if student still wants to enroll (no conflicts)
            if (!hasTimeConflict(w.getStudent().getStudentId(), sectionId)) {
                // Remove from waitlist
                waitlistRepository.delete(w);
                
                // Create enrollment
                Enrollment enrollment = new Enrollment();
                enrollment.setStudent(w.getStudent());
                enrollment.setSection(section);
                enrollment.setStatus(Enrollment.EnrollmentStatus.ENROLLED);
                enrollmentRepository.save(enrollment);
                
                // Update section
                section.setEnrolledCount(section.getEnrolledCount() + 1);
                sectionRepository.save(section);
                
                // Update positions of remaining waitlist
                updateWaitlistPositions(sectionId);
            }
        }
    }
    
    private void updateWaitlistPositions(Long sectionId) {
        List<Waitlist> waitlist = waitlistRepository
            .findAllBySectionOrderedByPosition(sectionId);
        
        for (int i = 0; i < waitlist.size(); i++) {
            waitlist.get(i).setPosition(i + 1);
            waitlistRepository.save(waitlist.get(i));
        }
    }
}

