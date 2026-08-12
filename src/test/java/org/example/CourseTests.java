package org.example;

import javax.transaction.Transactional;
import lombok.Cleanup;
import org.example.courseEntity.*;
import org.example.courseUtil.HibernateUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class CourseTests {

    @BeforeEach
    void cleanDatabase() {
        @Cleanup var session = HibernateUtil.getSessionFactory().openSession();
        session.beginTransaction();

        // Удаляем в правильном порядке (из-за внешних ключей)
        session.createNativeQuery("DELETE FROM my_space.trainer_course").executeUpdate();
        session.createNativeQuery("DELETE FROM my_space.student_profile").executeUpdate();
        session.createNativeQuery("DELETE FROM my_space.student").executeUpdate();
        session.createNativeQuery("DELETE FROM my_space.trainer").executeUpdate();
        session.createNativeQuery("DELETE FROM my_space.course").executeUpdate();

        session.getTransaction().commit();
    }

    // 2. Найти всех студентов которые учатся на курсе "Java Enterprise"
    @Test
    @Transactional
    public void testFindStudentsByCourseName() {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Course course = Course.builder()
                .name("Java Enterprise")
                .description("Курс по Java EE")
                .build();
        session.save(course);

        Student s1 = Student.builder()
                .firstname("Иван")
                .lastname("Петров")
                .email("ivan@example.com")
                .course(course)
                .build();
        session.save(s1);

        Student s2 = Student.builder()
                .firstname("Мария")
                .lastname("Сидорова")
                .email("maria@example.com")
                .course(course)
                .build();
        session.save(s2);

        session.getTransaction().commit();

        @Cleanup var newSession = HibernateUtil.getSessionFactory().openSession();
        var students = newSession.createQuery(
                        "SELECT s FROM Student s JOIN s.course c WHERE c.name = :name", Student.class)
                .setParameter("name", "Java Enterprise")
                .list();

        System.out.println("Студентов на курсе: " + students.size());
        students.forEach(System.out::println);
    }

    // 3. Добавить таблицу student_profile с информацией об успеваемости
    @Test
    @Transactional
    public void testAddStudentProfile() {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Course course = Course.builder()
                .name("Java Enterprise")
                .build();
        session.save(course);

        Student student = Student.builder()
                .firstname("Алексей")
                .lastname("Смирнов")
                .email("alexey@example.com")
                .course(course)
                .build();
        session.save(student);

        StudentProfile profile = StudentProfile.builder()
                .averageGrade(BigDecimal.valueOf(8.5))
                .totalHours(120)
                .completed(true)
                .build();
        student.setProfile(profile);
        session.save(profile);

        session.getTransaction().commit();
    }

    // 4. Удалить всех студентов на курсе "Java Enterprise" со средней оценкой ниже 6
    @Test
    @Transactional
    public void testDeleteStudentsWithLowGrades() {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Course course = Course.builder()
                .name("Java Enterprise")
                .build();
        session.save(course);

        Student s1 = Student.builder()
                .firstname("Иван")
                .lastname("Петров")
                .email("ivan@example.com")
                .course(course)
                .build();
        session.save(s1);

        Student s2 = Student.builder()
                .firstname("Мария")
                .lastname("Сидорова")
                .email("maria@example.com")
                .course(course)
                .build();
        session.save(s2);

        StudentProfile p1 = StudentProfile.builder()
                .averageGrade(BigDecimal.valueOf(9.5))
                .build();
        s1.setProfile(p1);
        session.save(p1);

        StudentProfile p2 = StudentProfile.builder()
                .averageGrade(BigDecimal.valueOf(4.5))
                .build();
        s2.setProfile(p2);
        session.save(p2);

        session.getTransaction().commit();

        @Cleanup var newSession = HibernateUtil.getSessionFactory().openSession();
        newSession.beginTransaction();

        var studentsToDelete = newSession.createQuery(
                        "SELECT s FROM Student s JOIN s.profile p WHERE p.averageGrade < 6", Student.class)
                .list();

        studentsToDelete.forEach(newSession::delete);

        newSession.getTransaction().commit();

        @Cleanup var checkSession = HibernateUtil.getSessionFactory().openSession();
        var remaining = checkSession.createQuery("SELECT s FROM Student s", Student.class).list();
        System.out.println("Осталось студентов: " + remaining.size());
    }

    // 5. Добавить студента к курсу "Java Enterprise"
    @Test
    @Transactional
    public void testAddStudentToCourse() {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Course course = Course.builder()
                .name("Java Enterprise")
                .build();
        session.save(course);

        Student student = Student.builder()
                .firstname("Новый")
                .lastname("Студент")
                .email("new.student@example.com")
                .course(course)
                .build();
        session.save(student);

        session.getTransaction().commit();

        @Cleanup var newSession = HibernateUtil.getSessionFactory().openSession();
        var saved = newSession.get(Student.class, student.getId());
        System.out.println("Студент добавлен: " + saved);
    }

    // 6. Удалить курс "Java Enterprise"
    @Test
    @Transactional
    public void testDeleteCourse() {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Course course = Course.builder()
                .name("Java Enterprise")
                .build();
        session.save(course);

        session.getTransaction().commit();

        @Cleanup var deleteSession = HibernateUtil.getSessionFactory().openSession();
        deleteSession.beginTransaction();

        Course existing = deleteSession.get(Course.class, course.getId());
        deleteSession.delete(existing);

        deleteSession.getTransaction().commit();

        @Cleanup var checkSession = HibernateUtil.getSessionFactory().openSession();
        var deleted = checkSession.get(Course.class, course.getId());
        assertNull(deleted);
        System.out.println("Курс удалён!");
    }

    // 8. Добавить тест, сохраняющий нового тренера и список курсов, которые он ведет
    @Test
    @Transactional
    public void testSaveTrainerWithCourses() {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Course c1 = Course.builder()
                .name("Java Enterprise")
                .build();
        Course c2 = Course.builder()
                .name("Spring Framework")
                .build();
        session.save(c1);
        session.save(c2);

        Trainer trainer = Trainer.builder()
                .firstname("Иван")
                .lastname("Иванов")
                .email("ivan.ivanov@example.com")
                .specialty("Java")
                .build();

        trainer.addCourse(c1);
        trainer.addCourse(c2);

        session.save(trainer);

        session.getTransaction().commit();

        @Cleanup var newSession = HibernateUtil.getSessionFactory().openSession();
        var saved = newSession.get(Trainer.class, trainer.getId());
        System.out.println("Тренер: " + saved.getFirstname() + " " + saved.getLastname());
        System.out.println("Курсов: " + saved.getTrainerCourses().size());
    }

    // 9. Добавить тест для изменения курса
    @Test
    @Transactional
    public void testUpdateCourse() {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Course course = Course.builder()
                .name("Java Enterprise")
                .build();
        session.save(course);

        session.getTransaction().commit();

        @Cleanup var updateSession = HibernateUtil.getSessionFactory().openSession();
        updateSession.beginTransaction();

        Course existing = updateSession.get(Course.class, course.getId());
        existing.setName("Java Enterprise Advanced");
        updateSession.save(existing);

        updateSession.getTransaction().commit();

        @Cleanup var checkSession = HibernateUtil.getSessionFactory().openSession();
        var updated = checkSession.get(Course.class, course.getId());
        System.out.println("Обновлённое название: " + updated.getName());
    }

    // 10. Добавить тест для удаления курса
    @Test
    @Transactional
    public void testDeleteCourseById() {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Course course = Course.builder()
                .name("Java Enterprise")
                .build();
        session.save(course);

        session.getTransaction().commit();

        @Cleanup var deleteSession = HibernateUtil.getSessionFactory().openSession();
        deleteSession.beginTransaction();

        Course existing = deleteSession.get(Course.class, course.getId());
        deleteSession.delete(existing);

        deleteSession.getTransaction().commit();

        @Cleanup var checkSession = HibernateUtil.getSessionFactory().openSession();
        var deleted = checkSession.get(Course.class, course.getId());
        assertNull(deleted);
        System.out.println("Курс удалён по ID!");
    }
}