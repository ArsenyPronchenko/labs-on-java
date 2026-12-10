package com.pronchenko.labs.repository;

import com.pronchenko.labs.entity.Recipe;

import java.util.List;

public interface RecipeRepository {
    // Create (возвращает id созданной записи)
    int save(Recipe Recipe);

    // Read (возвращает null, если запись не найдена)
    Recipe findById(int id);

    // Read по второму параметру сущности из вашего варианта
    Recipe findByField(String field);

    List<Recipe> findAll();

    // Update (используйте id для поиска сущности, возвращайте false, если запись не найдена)
    boolean update(Recipe Recipe);

    // Delete
    void deleteById(int id);
}
