package com.aurionpro.payroll.mapper;

import com.aurionpro.payroll.dto.response.UserResponse;
import com.aurionpro.payroll.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toDto(User user);
}