package org.example.mapper;

import org.example.dto.CompanyUpdateDto;
import org.example.entity.Company;
import org.example.entity.User;

public class CompanyUpdateMapper implements Mapper<CompanyUpdateDto, Company>
{
    @Override
    public Company mapFrom(CompanyUpdateDto object) {
        return Company.builder()
                .id(object.id())
                .name(object.name())
                .build();
    }
}
