package com.pragma.plazoleta.usuarios.domain.usecase;

import com.pragma.plazoleta.usuarios.domain.api.IObjectServicePort;
import com.pragma.plazoleta.usuarios.domain.model.ObjectModel;
import com.pragma.plazoleta.usuarios.domain.spi.IObjectPersistencePort;

import java.util.List;

public class ObjectUseCase implements IObjectServicePort {

    private final IObjectPersistencePort objectPersistencePort;

    public ObjectUseCase(IObjectPersistencePort objectPersistencePort) {
        this.objectPersistencePort = objectPersistencePort;
    }

    @Override
    public void saveObject(ObjectModel objectModel) {
        objectPersistencePort.saveObject(objectModel);
    }

    @Override
    public List<ObjectModel> getAllObjects() {
        return objectPersistencePort.getAllObjects();
    }
}