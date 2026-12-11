package com.pronchenko.labs.controller;

import com.pronchenko.labs.BaseWithPostgresTest;
import com.pronchenko.labs.dto.CreateRecipeRequest;
import com.pronchenko.labs.entity.RecipeEntity;
import com.pronchenko.labs.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
public class RecipeControllerTest extends BaseWithPostgresTest {

    @Autowired
    private RecipeRepository repository;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void tearDown() {
        repository.deleteAll();
    }


    //  тесты на валидацию
    @Test
    void testSaveWithInvalidRequest() throws Exception {
        CreateRecipeRequest request = new CreateRecipeRequest("", -1);

        mockMvc.perform(post("/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation.error"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void testSaveWithBlankName() throws Exception {
        CreateRecipeRequest request = new CreateRecipeRequest("", 100);

        mockMvc.perform(post("/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation.error"))
                .andExpect(jsonPath("$.message").value("name: Название не должно быть пустым"));
    }

    @Test
    void testSaveWithNegativeCalories() throws Exception {
        CreateRecipeRequest request = new CreateRecipeRequest("Борщ", -10);

        mockMvc.perform(post("/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation.error"))
                .andExpect(jsonPath("$.message")
                        .value("calories: Калорийность не может быть отрицательной"));
    }

    @Test
    void testSaveWithNameTooLong() throws Exception {
        String longName = "a".repeat(256); // > @Size(max=255)
        CreateRecipeRequest request = new CreateRecipeRequest(longName, 100);

        mockMvc.perform(post("/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation.error"))
                .andExpect(jsonPath("$.message").value(containsString("size must be between 0 and 255")));
    }

    @Test
    void testSaveWithMaxNameLength() throws Exception {
        String maxName = "a".repeat(255);
        CreateRecipeRequest request = new CreateRecipeRequest(maxName, 100);

        mockMvc.perform(post("/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(maxName))
                .andExpect(jsonPath("$.calories").value(100));
    }

    @Test
    void testSaveWithZeroCalories() throws Exception {
        CreateRecipeRequest request = new CreateRecipeRequest("Вода", 0);

        mockMvc.perform(post("/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Вода"))
                .andExpect(jsonPath("$.calories").value(0));
    }

    // тесты на чтение
    @Test
    void testGetAllRecipes() throws Exception {
        repository.save(RecipeEntity.builder().name("Борщ").calories(150).build());
        repository.save(RecipeEntity.builder().name("Салат").calories(80).build());

        mockMvc.perform(get("/recipes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Борщ"))
                .andExpect(jsonPath("$[1].name").value("Салат"));
    }

    @Test
    void testGetRecipeById() throws Exception {
        RecipeEntity entity = repository.save(
                RecipeEntity.builder().name("Борщ").calories(150).build()
        );
        var id = entity.getId();

        mockMvc.perform(get("/recipes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Борщ"))
                .andExpect(jsonPath("$.calories").value(150));
    }

    @Test
    void testGetRecipeByIdNotFound() throws Exception {
        mockMvc.perform(get("/recipes/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("recipe.not.found"))
                .andExpect(jsonPath("$.message")
                        .value(containsString("Не смог найти рецепт по id")));
    }

    @Test
    void testGetRecipeByName() throws Exception {
        RecipeEntity entity = repository.save(
                RecipeEntity.builder().name("Борщ").calories(150).build()
        );

        mockMvc.perform(get("/recipes/search").param("field", "Борщ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(entity.getId()))
                .andExpect(jsonPath("$.name").value("Борщ"))
                .andExpect(jsonPath("$.calories").value(150));
    }

    @Test
    void testGetRecipeByNameNotFound() throws Exception {
        mockMvc.perform(get("/recipes/search").param("field", "Несуществующее блюдо"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("recipe.not.found"))
                .andExpect(jsonPath("$.message")
                        .value(containsString("Не смог найти рецепт по name")));
    }
}