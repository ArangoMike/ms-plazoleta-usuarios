package com.pragma.plazoleta.usuarios.application.handler.impl;

import com.pragma.plazoleta.usuarios.application.dto.request.ObjectRequestDto;
import com.pragma.plazoleta.usuarios.application.dto.response.ObjectResponseDto;
import com.pragma.plazoleta.usuarios.application.handler.IObjectHandler;
import com.pragma.plazoleta.usuarios.application.mapper.IObjectRequestMapper;
import com.pragma.plazoleta.usuarios.application.mapper.IObjectResponseMapper;
import com.pragma.plazoleta.usuarios.domain.api.IObjectServicePort;
import com.pragma.plazoleta.usuarios.domain.model.ObjectModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ObjectHandler implements IObjectHandler {

    private final IObjectServicePort objectServicePort;
    private final IObjectRequestMapper objectRequestMapper;
    private final IObjectResponseMapper objectResponseMapper;

    @Override
    public void saveObject(ObjectRequestDto objectRequestDto) {
        ObjectModel objectModel = objectRequestMapper.toObject(objectRequestDto);
        objectServicePort.saveObject(objectModel);
    }

    @Override
    public List<ObjectResponseDto> getAllObjects() {
        return objectResponseMapper.toResponseList(objectServicePort.getAllObjects());
    }
}