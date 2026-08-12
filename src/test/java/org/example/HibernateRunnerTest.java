package org.example;

import javax.persistence.*;
import javax.transaction.Transactional;

import lombok.Cleanup;
import org.example.entity.*;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

public class HibernateRunnerTest {

    @Test
    public void checkHQL()
    {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Company company = Company.builder()
                .name(java.util.UUID.randomUUID().toString())
                .build();
        Company company1 = Company.builder()
                .name(java.util.UUID.randomUUID().toString())
                .build();
        User user = User.builder()
                .username(java.util.UUID.randomUUID().toString())
                .personalInfo(PersonalInfo.builder()
                        .firstname("NF")
                        .build())
                .build();
        User user1 = User.builder()
                .username(java.util.UUID.randomUUID().toString())
                .personalInfo(PersonalInfo.builder()
                        .firstname("WER")
                        .build())
                .build();

        company.addUser(user);
        company1.addUser(user1);
        session.save(company);
        session.save(company1);

        String name = "NF";
        String nameCompany = java.util.UUID.randomUUID().toString();

        var users = session.createNamedQuery("findUserByNameAndCompany")
                .setParameter("firstname", name)
                .setParameter("company", nameCompany)
                .list();

        System.out.println(users);

        session.getTransaction().commit();
    }

    @Test
    public void checkInheritance()
    {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        var company = Company.builder()
                .name(java.util.UUID.randomUUID().toString())
                .build();

        session.save(company);

        session.flush();
        session.clear();

        var programmer1 = session.get(Profile.class, 1L);
        var manager1 = session.get(User.class, 2L);

        System.out.println(programmer1);
        System.out.println(manager1);

        session.getTransaction().commit();
    }

    @Test
    public void checkH2()
    {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        var company = Company.builder()
                .name(java.util.UUID.randomUUID().toString())
                .build();

        session.save(company);

        session.getTransaction().commit();
    }

    @Test
    @Transactional
    public void checkIneToMany()
    {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Company company = Company.builder()
                .name(java.util.UUID.randomUUID().toString())
                .build();
        User user = User.builder()
                .username(java.util.UUID.randomUUID().toString())
                .build();

        company.addUser(user);
        session.save(company);

        session.getTransaction().commit();
    }

    @Test
    @Transactional
    public void checkOrphalRemoval()
    {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Company company = Company.builder().name(java.util.UUID.randomUUID().toString()).build();
        session.save(company);
        
        company.getUsers().removeIf(user -> user.getId().equals(1L));

        session.getTransaction().commit();
    }

    @Test
    public void checkOneToOne()
    {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        User user = User.builder()
                .username(java.util.UUID.randomUUID().toString())
                .build();
        Profile profile = Profile.builder()
                .language("PUPA")
                .street("Bolshoy nova prospect")
                .build();

        session.save(user);
        profile.setUser(user);
        session.save(profile);

        session.getTransaction().commit();
    }

    @Test
    public void checkManyToMany()
    {
        var sessionFactory = HibernateUtil.getSessionFactory();
        @Cleanup var session = sessionFactory.openSession();
        session.beginTransaction();

        Chat chat = Chat.builder().name("Test Chat").build();
        session.save(chat);
        
        User user = User.builder().username(java.util.UUID.randomUUID().toString()).build();
        session.save(user);
//        UserChat userChat = UserChat.builder()
//                .createdAt(Instant.now())
//                .createdBy("Durov Pasha")
//                .build();

        UserChat userChat = new UserChat();
        userChat.setChat(chat);
        userChat.setUser(user);

        session.save(userChat);

        session.getTransaction().commit();
    }
}

