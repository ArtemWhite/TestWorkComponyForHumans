package org.example.mapper;

import lombok.RequiredArgsConstructor;
import org.example.dto.CompanyReadDto;
import org.example.dto.UserReadDto;
import org.example.entity.User;


@RequiredArgsConstructor
public class UserReadMapper implements Mapper<User, UserReadDto>
{
    private final CompanyReadMapper companyReadMapper;

    @Override
    public UserReadDto mapFrom(User object) {
        return new UserReadDto(object.getId(),
                object.getPersonalInfo(),
                object.getUsername(),
                object.getRole(),
                companyReadMapper.mapFrom(object.getCompany()));
    }
}
