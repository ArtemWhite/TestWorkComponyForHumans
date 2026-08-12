package org.example.mapper;

import org.example.dto.CompanyCreateDto;
import org.example.entity.Company;

public class CompanyCreateMapper implements Mapper<CompanyCreateDto, Company>{
    @Override
    public Company mapFrom(CompanyCreateDto object) {
        return Company.builder()
                .name(object.name())
                .build();
    }
}
