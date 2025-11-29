package com.ra2.spring_jdbc_mysql.model;

import java.time.LocalDateTime;

public class Customer {
    private Long id;
    private String name;
    private String description;
    private Integer age;
    private String course;
    private LocalDateTime dataCreated;
    private LocalDateTime dataUpdated;
    private String imagePath;

    public Customer() {}

    public Customer(String name, String description, Integer age, String course) {
        this.name = name;
        this.description = description;
        this.age = age;
        this.course = course;
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public LocalDateTime getDataCreated() { return dataCreated; }
    public void setDataCreated(LocalDateTime dataCreated) { this.dataCreated = dataCreated; }

    public LocalDateTime getDataUpdated() { return dataUpdated; }
    public void setDataUpdated(LocalDateTime dataUpdated) { this.dataUpdated = dataUpdated; }

    public String getImagePath() { return imagePath;}
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    @Override
    public String toString() {
        return String.format("ID: %d, Nom: %s, Edat: %d, Curs: %s, Creat: %s, Actualitzat: %s",
                id, name, age, course, dataCreated, dataUpdated);
    }
}