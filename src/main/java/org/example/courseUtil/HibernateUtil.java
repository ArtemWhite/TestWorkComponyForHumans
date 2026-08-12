package org.example.courseUtil;

import org.example.courseEntity.*;
import org.hibernate.SessionFactory;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration().configure("hibernate.cfg.xml");
            configuration.addAnnotatedClass(Course.class);
            configuration.addAnnotatedClass(Student.class);
            configuration.addAnnotatedClass(StudentProfile.class);
            configuration.addAnnotatedClass(Trainer.class);
            configuration.addAnnotatedClass(TrainerCourse.class);
            configuration.setPhysicalNamingStrategy(new CamelCaseToUnderscoresNamingStrategy());
            return configuration.buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Ошибка создания SessionFactory: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        if (SESSION_FACTORY != null) {
            SESSION_FACTORY.close();
        }
    }
}