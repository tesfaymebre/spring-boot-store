package com.codewithmosh.store.mappers;

import java.time.LocalDateTime;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import com.codewithmosh.store.dtos.RegisterUserDto;
import com.codewithmosh.store.dtos.UpdateUserDto;
import com.codewithmosh.store.dtos.UserDto;
import com.codewithmosh.store.entities.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "createdAt", source = "id", qualifiedByName = "currentDateTime")
    UserDto toDto(User user);

    @Named("currentDateTime")
    default LocalDateTime currentDateTime(Long ignored) {
        return LocalDateTime.now();
    }

    User toEntity(RegisterUserDto registerUserDto);
    void updateEntity(UpdateUserDto updateUserDto, @MappingTarget User user);
}
