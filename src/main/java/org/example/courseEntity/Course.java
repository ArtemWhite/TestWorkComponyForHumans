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
@Table(name = "course", schema = "my_space")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @Column(name = "created_at")
    private Instant createdAt;

    @Builder.Default
    @OneToMany(mappedBy = "course", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Student> students = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "course", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TrainerCourse> trainerCourses = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public void addStudent(Student student) {
        students.add(student);
        student.setCourse(this);
    }

    public void removeStudent(Student student) {
        students.remove(student);
        student.setCourse(null);
    }

    public void addTrainer(Trainer trainer) {
        TrainerCourse tc = TrainerCourse.builder()
                .trainer(trainer)
                .course(this)
                .build();
        trainerCourses.add(tc);
        trainer.getTrainerCourses().add(tc);
    }

    public void removeTrainer(Trainer trainer) {
        trainerCourses.removeIf(tc -> tc.getTrainer().equals(trainer));
        trainer.getTrainerCourses().removeIf(tc -> tc.getCourse().equals(this));
    }

    @Override
    public String toString() {
        return "Course{id=" + id + ", name='" + name + "'}";
    }
}