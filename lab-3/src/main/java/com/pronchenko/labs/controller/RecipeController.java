package com.pronchenko.labs.controller;

import com.pronchenko.labs.dto.CreateRecipeRequest;
import com.pronchenko.labs.dto.Recipe;
import com.pronchenko.labs.entity.RecipeEntity;
import com.pronchenko.labs.mapper.RecipeMapper;
import com.pronchenko.labs.service.RecipeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService service;
    private final RecipeMapper mapper;

    @PostMapping
    public Recipe create(@Valid @RequestBody CreateRecipeRequest request) {
        log.info("Request to create recipe: {}", request);
        int id = service.save(request.getName(), request.getCalories());
        return mapper.toDto(service.findById(id));
    }

    @GetMapping
    public List<Recipe> getAll() {
        log.info("Request to get all recipes");
        return service.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    @GetMapping("/search")
    public Recipe getByField(@RequestParam("field") String field) {
        log.info("Request to get recipe by field: {}", field);
        return mapper.toDto(service.findByName(field));
    }

    @GetMapping("/{id}")
    public Recipe getById(@PathVariable int id) {
        log.info("Request to get recipe by id: {}", id);
        return mapper.toDto(service.findById(id));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable int id,
                       @Valid @RequestBody CreateRecipeRequest request) {
        log.info("Request to update recipe id {}: {}", id, request);
        RecipeEntity entity = RecipeEntity.builder()
                .id(id)
                .name(request.getName())
                .calories(request.getCalories())
                .build();
        service.update(entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        log.info("Request to delete recipe id: {}", id);
        service.deleteById(id);
    }
}