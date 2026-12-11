package com.pronchenko.labs.service;

import com.pronchenko.labs.entity.RecipeEntity;
import com.pronchenko.labs.exceptions.NotFoundException;
import com.pronchenko.labs.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Слой бизнес логики
 */
@Service
@RequiredArgsConstructor
public class RecipeServiceComplete implements RecipeService {

    private final RecipeRepository repository;

    @Override
    @Transactional
    public int save(String name, int calories) {
        RecipeEntity entity = RecipeEntity.builder()
                .name(name)
                .calories(calories)
                .build();
        entity = repository.save(entity);
        return entity.getId();
    }

    @Override
    @Transactional(readOnly = true)
    public RecipeEntity findById(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Не смог найти рецепт по id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public RecipeEntity findByName(String name) {
        return repository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Не смог найти рецепт по name: " + name));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecipeEntity> findAll() {
        List<RecipeEntity> recipes = StreamSupport
                .stream(repository.findAll().spliterator(), false)
                .toList();
        if (recipes.isEmpty()) {
            throw new NotFoundException("Не смог найти рецепты для findAll");
        }
        return recipes;
    }

    @Override
    @Transactional
    public void update(RecipeEntity recipeEntity) {
        if (!repository.existsById(recipeEntity.getId())) {
            throw new NotFoundException("Не смог найти рецепт для update, id: " + recipeEntity.getId());
        }
        repository.save(recipeEntity);
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Не смог найти рецепт для delete, id: " + id);
        }
        repository.deleteById(id);
    }
}