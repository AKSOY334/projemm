package com.university.dao;

import com.university.entity.Timetable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface TimetableRepository extends JpaRepository<Timetable, Long> {
    List<Timetable> findBySection_SectionId(Long sectionId);
    
    @Query("SELECT t FROM Timetable t WHERE t.section.sectionId = :sectionId")
    List<Timetable> findAllBySectionId(@Param("sectionId") Long sectionId);
    
    @Query("SELECT t1 FROM Timetable t1, Timetable t2 " +
           "WHERE t1.dayOfWeek = t2.dayOfWeek " +
           "AND t1.section.sectionId = :sectionId1 " +
           "AND t2.section.sectionId = :sectionId2 " +
           "AND (t1.startTime < t2.endTime AND t1.endTime > t2.startTime)")
    List<Timetable> findConflictingTimetables(@Param("sectionId1") Long sectionId1,
                                             @Param("sectionId2") Long sectionId2);
}

