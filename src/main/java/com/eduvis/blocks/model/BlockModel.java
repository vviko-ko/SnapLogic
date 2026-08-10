package com.eduvis.blocks.model;

import java.util.UUID;

public abstract class BlockModel {

    private final String id;

    protected BlockModel() {
        this.id = UUID.randomUUID().toString();
    }

    public String getId() {
        return id;
    }

    public abstract String describe();
}
