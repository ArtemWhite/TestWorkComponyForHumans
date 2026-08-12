package org.example.mapper;

import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.example.dao.CompanyRepository;
import org.example.dto.CompanyCreateDto;
import org.example.dto.CompanyUpdateDto;
import org.example.dto.UserUpdateDto;
import org.example.entity.User;

@RequiredArgsConstructor
public class UserUpdateMapper implements Mapper<UserUpdateDto, User>{

    private final CompanyUpdateMapper companyUpdateMapper;
    @Override
    public User mapFrom(UserUpdateDto object) {
        return User.builder()
                .id(object.id())
                .personalInfo(object.personalInfo())
                .username(object.username())
                .role(object.role())
                .company(companyUpdateMapper.mapFrom(object.company()))
                .build();
    }
}
