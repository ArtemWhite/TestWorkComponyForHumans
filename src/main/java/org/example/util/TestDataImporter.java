package org.example.util;

import lombok.experimental.UtilityClass;
import org.example.entity.Company;
import org.example.entity.Payment;
import org.example.entity.PersonalInfo;
import org.example.entity.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@UtilityClass
public class TestDataImporter {

    public void importData(SessionFactory sessionFactory) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            session.createNativeQuery("UPDATE my_space.payment SET version = 0 WHERE version IS NULL")
                    .executeUpdate();

            Company google = saveCompany(session, "Google");
            Company apple = saveCompany(session, "Apple");
            Company microsoft = saveCompany(session, "Microsoft");

            User sergey = saveUser(session, "Sergey", "Brin", LocalDate.of(1973, 8, 21), google);
            User steve = saveUser(session, "Steve", "Jobs", LocalDate.of(1955, 2, 24), apple);
            User bill = saveUser(session, "Bill", "Gates", LocalDate.of(1955, 10, 28), microsoft);
            User tim = saveUser(session, "Tim", "Cook", LocalDate.of(1960, 11, 1), apple);
            User sundar = saveUser(session, "Sundar", "Pichai", LocalDate.of(1972, 6, 10), google);

            savePayment(session, sergey, 500);
            savePayment(session, sergey, 300);
            savePayment(session, steve, 450);
            savePayment(session, steve, 600);
            savePayment(session, bill, 100);
            savePayment(session, tim, 400);
            savePayment(session, sundar, 550);

            session.getTransaction().commit();
        }
    }

    private Company saveCompany(Session session, String name) {
        Company company = Company.builder()
                .name(name + " " + UUID.randomUUID().toString().substring(0, 5))
                .build();
        session.save(company);
        return company;
    }

    private User saveUser(Session session, String firstname, String lastname, LocalDate birthDate, Company company) {
        User user = User.builder()
                .username(firstname.toLowerCase() + "." + lastname.toLowerCase() + "@" + UUID.randomUUID().toString().substring(0, 5) + ".com")
                .personalInfo(PersonalInfo.builder()
                        .firstname(firstname)
                        .lastname(lastname)
                        .birthDate(new org.example.entity.BirthDay(birthDate))
                        .build())
                .company(company)
                .build();
        session.save(user);
        return user;
    }

    private void savePayment(Session session, User user, double amount) {
        Payment payment = Payment.builder()
                .user(user)
                .amount(BigDecimal.valueOf(amount))
                .build();
        session.save(payment);
    }
}
