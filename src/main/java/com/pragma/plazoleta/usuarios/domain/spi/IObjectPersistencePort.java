package com.pragma.plazoleta.usuarios.domain.spi;

import com.pragma.plazoleta.usuarios.domain.model.ObjectModel;
import java.util.List;

public interface IObjectPersistencePort {
    ObjectModel saveObject(ObjectModel objectModel);

    List<ObjectModel> getAllObjects();
}