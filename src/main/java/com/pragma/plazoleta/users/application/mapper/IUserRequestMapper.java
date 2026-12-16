package com.pragma.plazoleta.users.application.mapper;

import com.pragma.plazoleta.users.application.dto.request.CreateCustomerRequestDto;
import com.pragma.plazoleta.users.application.dto.request.CreateEmployeeRequestDto;
import com.pragma.plazoleta.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.plazoleta.users.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IUserRequestMapper {
    User toUser(CreateOwnerRequestDto requestDto);

    User toUser(CreateEmployeeRequestDto requestDto);

    User toUser(CreateCustomerRequestDto requestDto);
}