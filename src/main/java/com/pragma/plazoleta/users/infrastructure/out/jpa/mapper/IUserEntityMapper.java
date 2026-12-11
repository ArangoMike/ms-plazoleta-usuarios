package com.pragma.plazoleta.users.infrastructure.out.jpa.mapper;

import com.pragma.plazoleta.users.domain.model.Role;
import com.pragma.plazoleta.users.domain.model.User;
import com.pragma.plazoleta.users.infrastructure.out.jpa.entity.RoleEntity;
import com.pragma.plazoleta.users.infrastructure.out.jpa.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IUserEntityMapper {

    @Mapping(target = "role", ignore = true)
    UserEntity toEntity(User user);

    User toUser(UserEntity entity);

    default Role toRole(RoleEntity roleEntity) {
        return roleEntity == null ? null : Role.valueOf(roleEntity.getName());
    }
}