package com.timetable.model;

/**
 * Abstract class representing a human stakeholder in the academic system.
 * Demonstrates Object-Oriented Abstraction and Inheritance.
 */
public abstract class Person {
    private String id;
    private String name;
    private String email;

    public Person(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Abstract method to be overridden by subclasses.
     */
    public abstract String getRoleDescription();

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
