package com.university.dao;

import com.university.entity.Enrollment;
import com.university.entity.Enrollment.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudent_StudentId(Long studentId);
    List<Enrollment> findBySection_SectionId(Long sectionId);
    Optional<Enrollment> findByStudent_StudentIdAndSection_SectionId(Long studentId, Long sectionId);
    
    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.section.sectionId = :sectionId " +
           "AND e.status = :status")
    long countBySectionIdAndStatus(@Param("sectionId") Long sectionId, 
                                    @Param("status") EnrollmentStatus status);
    
    @Query("SELECT e FROM Enrollment e WHERE e.student.studentId = :studentId " +
           "AND e.status = 'ENROLLED'")
    List<Enrollment> findActiveEnrollmentsByStudent(@Param("studentId") Long studentId);
}

