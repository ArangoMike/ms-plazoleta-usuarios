package com.pragma.plazoleta.usuarios.application.handler;

import com.pragma.plazoleta.usuarios.application.dto.request.ObjectRequestDto;
import com.pragma.plazoleta.usuarios.application.dto.response.ObjectResponseDto;

import java.util.List;

public interface IObjectHandler {

    void saveObject(ObjectRequestDto objectRequestDto);

    List<ObjectResponseDto> getAllObjects();
}