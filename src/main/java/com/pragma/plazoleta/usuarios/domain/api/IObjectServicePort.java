package com.pragma.plazoleta.usuarios.domain.api;

import com.pragma.plazoleta.usuarios.domain.model.ObjectModel;

import java.util.List;

public interface IObjectServicePort {

    void saveObject(ObjectModel objectModel);

    List<ObjectModel> getAllObjects();
}