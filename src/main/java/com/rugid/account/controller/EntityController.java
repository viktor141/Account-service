package com.rugid.account.controller;

import java.util.List;

public abstract class EntityController<Entity, IDType> {

    protected final GetEntityUseCase<Entity, IDType> getEntityUseCase;

    protected EntityController(
            GetEntityUseCase<Entity, IDType> getEntityUseCase
    ) {
        this.getEntityUseCase = getEntityUseCase;
    }

    protected List<Entity> getAll(SearchParameters searchParameters) {
        return getEntityUseCase.getAll(searchParameters);

    }

    protected Entity getEntity(IDType id) {
        return getEntityUseCase.getById(id);
    }

    protected Entity getEntity(IDType id, SearchParameters searchParameters) {
        return getEntityUseCase.getById(id, searchParameters);
    }

}