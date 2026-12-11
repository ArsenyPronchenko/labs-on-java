package com.pronchenko.labs.service;

import com.pronchenko.labs.entity.RecipeEntity;

import java.util.List;

public interface RecipeService {
    // Create (возвращает id созданной записи)
    int save(String name, int calories);

    // Read (бросает исключение, если запись не найдена)
    RecipeEntity findById(int id);

    // Read (бросает исключение, если запись не найдена)
    RecipeEntity findByName(String name);

    List<RecipeEntity> findAll();

    // Update (используйте id для поиска сущности и бросайте исключение, если запись не найдена)
    void update(RecipeEntity recipeEntity);

    // Delete
    void deleteById(int id);
}