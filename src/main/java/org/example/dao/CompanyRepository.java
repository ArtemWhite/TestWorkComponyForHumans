package org.example.dao;

import org.example.entity.Company;

import javax.persistence.EntityManager;

public class CompanyRepository extends BaseRepository<Integer, Company>
{
    public CompanyRepository(EntityManager entityManager) {
        super(Company.class, entityManager);
    }
}
