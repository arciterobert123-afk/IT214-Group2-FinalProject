package com.inventory.model;

public abstract class BaseEntity {
    private long id;

    protected BaseEntity() {
    }

    protected BaseEntity(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}
