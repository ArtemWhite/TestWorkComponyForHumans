package org.example.mapper;

import lombok.RequiredArgsConstructor;
import org.example.dto.CompanyReadDto;
import org.example.entity.Company;

@RequiredArgsConstructor
public class CompanyReadMapper implements Mapper<Company, CompanyReadDto>{
    @Override
    public CompanyReadDto mapFrom(Company object) {
        return new CompanyReadDto(object.getId(),
                object.getName());
    }
}
