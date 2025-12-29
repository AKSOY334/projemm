package com.university.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "sections")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Section {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "section_id")
    private Long sectionId;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne
    @JoinColumn(name = "instructor_id")
    private Instructor instructor;

    @Column(name = "section_code", nullable = false, length = 20)
    private String sectionCode;

    @Column(nullable = false, length = 20)
    private String semester;

    @Column(name = "academic_year", nullable = false, length = 10)
    private String academicYear;

    @Column(nullable = false)
    private Integer quota = 30;

    @Column(name = "enrolled_count")
    private Integer enrolledCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SectionStatus status = SectionStatus.OPEN;

    @OneToMany(mappedBy = "section", cascade = CascadeType.ALL)
    private List<Timetable> timetables;

    @OneToMany(mappedBy = "section", cascade = CascadeType.ALL)
    private List<Enrollment> enrollments;

    public enum SectionStatus {
        OPEN, CLOSED, CANCELLED
    }

    public boolean isFull() {
        return enrolledCount >= quota;
    }

    public int getAvailableSlots() {
        return Math.max(0, quota - enrolledCount);
    }
}

