package org.example;

import com.querydsl.core.Tuple;
import org.example.dao.UserDao;
import org.example.dto.PaymentFilter;
import org.example.entity.Payment;
import org.example.entity.PersonalInfo;
import org.example.entity.User;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class DaoUserTest {

    private Session session;

    @BeforeEach
    void setUp() {
        var sessionFactory = HibernateUtil.getSessionFactory();
        session = sessionFactory.openSession();
        session.beginTransaction();
    }

    @AfterEach
    void tearDown() {
        if (session != null) {
            session.getTransaction().rollback();
            session.close();
        }
    }

    private User createUser(String firstname, String lastname) {
        User user = User.builder()
                .username(UUID.randomUUID().toString())
                .personalInfo(PersonalInfo.builder().firstname(firstname).lastname(lastname).build())
                .build();
        session.save(user);
        return user;
    }

    private Payment createPayment(User user, String amount) {
        Payment payment = Payment.builder()
                .amount(new BigDecimal(amount))
                .user(user)
                .build();
        session.save(payment);
        return payment;
    }

    private void prepareTestData() {
        User sergey = createUser("Sergey Brin", "");
        User steve = createUser("Steve Jobs", "");
        User bill = createUser("Bill Gates", "");

        createPayment(sergey, "500.0");
        createPayment(steve, "450.0");
        createPayment(bill, "100.0");
        session.flush();
    }

    @Test
    void isItPossible() {
        prepareTestData();

        UserDao userDao = UserDao.getInstance();
        List<Tuple> results = userDao.isItPossible(session);

        assertThat(results).hasSize(2);

        List<String> names = results.stream()
                .map(r -> r.get(0, User.class).fullName())
                .collect(Collectors.toList());

        assertThat(names).contains("Sergey Brin ", "Steve Jobs ");

        List<Double> averagePayments = results.stream()
                .map(r -> r.get(1, Double.class))
                .collect(Collectors.toList());

        assertThat(averagePayments).contains(500.0, 450.0);
    }

    @Test
    void testFindAveragePaymentAmountByFirstAndLastName() {
        User john = createUser("John", "Doe");
        createPayment(john, "100.0");
        createPayment(john, "200.0");
        session.flush();

        UserDao userDao = UserDao.getInstance();
        PaymentFilter filter = PaymentFilter.builder()
                .firstname("John")
                .lastname("Doe")
                .build();

        Double avg = userDao.findAveragePaymentAmountByFirstAndLastName(session, filter);

        assertThat(avg).isEqualTo(150.0);
    }
}

