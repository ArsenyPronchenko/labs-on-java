package com.pronchenko.labs.entity;

import java.util.Objects;

public class Recipe {

    // 26 Recipe: id (int), name (String), calories (int)

    private Integer id;
    private String name;
    private Integer calories;

    public Recipe() {
    }

    public Recipe(Integer id, String name, Integer calories) {
        this.id = id;
        this.name = name;
        this.calories = calories;
    }

    // новый конструктор для создания ещё не сохранённой сущности
    public Recipe(String name, Integer calories) {
        this.name = name;
        this.calories = calories;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getCalories() {
        return calories;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCalories(Integer calories) {
        this.calories = calories;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Recipe recipe)) return false;
        return Objects.equals(id, recipe.id)
                && Objects.equals(name, recipe.name)
                && Objects.equals(calories, recipe.calories);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, calories);
    }

    @Override
    public String toString() {
        return "Recipe{id=" + id + ", name='" + name + "', calories=" + calories + '}';
    }
}