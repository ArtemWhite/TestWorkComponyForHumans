package org.example.courseEntity;

import javax.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "student_profile", schema = "my_space")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", unique = true, nullable = false)
    private Student student;

    @Column(name = "average_grade", precision = 3, scale = 2)
    private BigDecimal averageGrade;

    @Column(name = "total_hours")
    @Builder.Default
    private Integer totalHours = 0;

    @Builder.Default
    private Boolean completed = false;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }

    public boolean isPassing() {
        return averageGrade != null && averageGrade.compareTo(BigDecimal.valueOf(6)) >= 0;
    }

    @Override
    public String toString() {
        return "StudentProfile{id=" + id + ", averageGrade=" + averageGrade + "}";
    }
}