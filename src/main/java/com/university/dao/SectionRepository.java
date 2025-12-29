package com.university.dao;

import com.university.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {
    List<Section> findByCourse_CourseId(Long courseId);
    List<Section> findByInstructor_InstructorId(Long instructorId);
    List<Section> findBySemesterAndAcademicYear(String semester, String academicYear);
    
    @Query("SELECT s FROM Section s WHERE s.course.courseId = :courseId " +
           "AND s.sectionCode = :sectionCode AND s.semester = :semester " +
           "AND s.academicYear = :academicYear")
    Optional<Section> findUniqueSection(@Param("courseId") Long courseId,
                                       @Param("sectionCode") String sectionCode,
                                       @Param("semester") String semester,
                                       @Param("academicYear") String academicYear);
}

