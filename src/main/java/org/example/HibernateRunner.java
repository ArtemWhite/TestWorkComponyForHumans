package org.example;

import lombok.extern.slf4j.Slf4j;
import org.example.dao.CompanyRepository;
import org.example.dao.PaymentRepository;
import org.example.dao.UserRepository;
import org.example.dto.UserCreateDto;
import org.example.entity.*;
import org.example.mapper.CompanyReadMapper;
import org.example.mapper.UserCreateMapper;
import org.example.mapper.UserReadMapper;
import org.example.service.UserService;
import org.example.util.HibernateUtil;
import org.example.util.TestDataImporter;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import javax.persistence.LockModeType;
import javax.persistence.OptimisticLockException;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
public class HibernateRunner
{
    public static void main(String[] args) {
        try (SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
             var session = (Session) Proxy.newProxyInstance(SessionFactory.class.getClassLoader(),
                     new Class[]{Session.class},
                     (proxy, method, args1) -> method.invoke(sessionFactory.getCurrentSession(), args1))
        ) {

            session.beginTransaction();

            var companyReadMapper = new CompanyReadMapper();
            var userReadMapper = new UserReadMapper(companyReadMapper);

            var userRepository = new UserRepository(session);
            var companyRepository = new CompanyRepository(session);

            UserCreateDto userCreateDto = new UserCreateDto(
                    PersonalInfo.builder()
                            .firstname("Bob")
                            .lastname("Filiper")
                            .birthDate(new BirthDay(LocalDate.now()))
                            .build(),
                    "user_" + System.currentTimeMillis() + "@gmail.com",
                    Role.USER,
                    1
            );

            var userCreateMapper = new UserCreateMapper(companyRepository);
            var userService = new UserService(userRepository, userReadMapper, userCreateMapper);
            userService.findById(1L).ifPresent(System.out::println);

            System.out.println(userService.create(userCreateDto));

            session.getTransaction().commit();
        }
    }
}
