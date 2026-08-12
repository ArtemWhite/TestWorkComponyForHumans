package org.example.courseEntity;

import javax.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "trainer", schema = "my_space")
public class Trainer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstname;

    @Column(nullable = false)
    private String lastname;

    @Column(nullable = false, unique = true)
    private String email;

    private String specialty;

    @Column(name = "hired_at")
    private Instant hiredAt;

    @Builder.Default
    @OneToMany(mappedBy = "trainer", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TrainerCourse> trainerCourses = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (hiredAt == null) {
            hiredAt = Instant.now();
        }
    }

    public void addCourse(Course course) {
        TrainerCourse tc = TrainerCourse.builder()
                .trainer(this)
                .course(course)
                .build();
        trainerCourses.add(tc);
        course.getTrainerCourses().add(tc);
    }

    public void removeCourse(Course course) {
        trainerCourses.removeIf(tc -> tc.getCourse().equals(course));
        course.getTrainerCourses().removeIf(tc -> tc.getTrainer().equals(this));
    }

    @Override
    public String toString() {
        return "Trainer{id=" + id + ", name='" + firstname + " " + lastname + "'}";
    }
}