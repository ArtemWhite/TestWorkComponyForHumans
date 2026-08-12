package org.example.dao;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQuery;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.example.dto.PaymentFilter;
import org.example.entity.*;
import org.hibernate.Session;

import javax.print.DocFlavor;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.example.entity.QCompany.*;
import static org.example.entity.QCompany.company;
import static org.example.entity.QPayment.*;
import static org.example.entity.QUser.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserDao {
    private static final UserDao INSTANCE = new UserDao();

    public List<User> findAll(Session session)
    {
        return new JPAQuery<User>(session).select(user).from(user).fetch();
    }

    public List<User> findAllByFirstName(Session session, String firstname)
    {
        return new JPAQuery<User>(session).select(user).from(user)
                .where(user.personalInfo().firstname.eq(firstname)).fetch();
    }

    public List<User> findLimitedUsersOrderedByBirthday(Session session, int limit)
    {
        return new JPAQuery<User>(session).select(user).from(user)
                .orderBy(new OrderSpecifier(Order.ASC, user.personalInfo().birthDate))
                .limit(limit).fetch();
    }

    public List<User> findAllByCompanyName(Session session, String companyName)
    {
        return new JPAQuery<User>(session).select(user).from(company)
                .join(company.users, user)
                .where(company.name.eq(companyName))
                .fetch();
    }

    public List<Payment> findAllPaymentsByCompanyName(Session session, String company)
    {
        return new JPAQuery<Payment>(session).select(payment)
                .from(QCompany.company)
                .join(QCompany.company.users, user)
                .join(user.payments, payment)
                .where(QCompany.company.name.eq(company))
                .orderBy(user.personalInfo().firstname.asc(), payment.amount.asc())
                .fetch();
    }

    public Double findAveragePaymentAmountByFirstAndLastName(Session session, PaymentFilter filter)
    {
//        List<Predicate> predicates = new ArrayList<>();
//        if (filter.getFirstname() != null)
//            predicates.add(user.personalInfo().firstname.eq(filter.getFirstname()));
//
//        if (filter.getLastname() != null)
//            predicates.add(user.personalInfo().lastname.eq(filter.getLastname()));

        var predicate = QPredicate.builder()
                .add(filter.getFirstname(), user.personalInfo().firstname::eq)
                .add(filter.getLastname(), user.personalInfo().lastname::eq)
                .buildAnd();

        return new JPAQuery<Double>(session)
                .select(payment.amount.avg())
                .from(payment)
                .join(payment.user(), user)
                .where(predicate)
                .fetchOne();
    }

    public List<Tuple> findCompanyNamesWithAvgUserPaymentsOrderedByCompanyName(Session session)
    {
        return new JPAQuery<Tuple>(session)
                .select(company.name, payment.amount.avg())
                .from(company)
                .join(company.users, user)
                .join(user.payments, payment)
                .groupBy(company.name)
                .orderBy(company.name.asc())
                .fetch();
    }

    public List<Tuple> isItPossible(Session session)
    {
        return new JPAQuery<Tuple>(session)
                .select(user, payment.amount.avg())
                .from(user)
                .join(user.payments, payment)
                .groupBy(user.id)
                .having(payment.amount.avg().gt(
                        JPAExpressions.select(payment.amount.avg())
                                .from(payment)
                ))
                .orderBy(user.personalInfo().firstname.asc())
                .fetch();
    }

    public static UserDao getInstance()
    {
        return INSTANCE;
    }
}
