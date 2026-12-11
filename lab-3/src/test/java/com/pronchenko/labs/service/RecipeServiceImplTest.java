package com.pronchenko.labs.service;

import com.pronchenko.labs.BaseWithPostgresTest;
import com.pronchenko.labs.entity.RecipeEntity;
import com.pronchenko.labs.exceptions.NotFoundException;
import com.pronchenko.labs.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeServiceImplTest extends BaseWithPostgresTest {

    @Autowired
    private RecipeRepository repository;

    @Autowired
    private RecipeService service;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }


    // findById
    @Test
    void testFindByIdWithExistingId() {
        // Arrange
        RecipeEntity saved = repository.save(
                RecipeEntity.builder().name("Борщ").calories(150).build()
        );
        int id = saved.getId();

        // Act
        RecipeEntity response = service.findById(id);

        // Assert
        assertNotNull(response);
        assertEquals(id, response.getId());
        assertEquals("Борщ", response.getName());
        assertEquals(150, response.getCalories());
    }

    @Test
    void testFindByIdWithNonExistingId() {
        assertThrows(NotFoundException.class, () -> service.findById(999_999));
    }


    // findByName
    @Test
    void testFindByName() {
        // Arrange
        repository.save(RecipeEntity.builder().name("Салат").calories(80).build());

        // Act
        RecipeEntity response = service.findByName("Салат");

        // Assert
        assertNotNull(response);
        assertEquals("Салат", response.getName());
        assertEquals(80, response.getCalories());
    }

    @Test
    void testFindByNameNotFound() {
        assertThrows(NotFoundException.class,
                () -> service.findByName("Несуществующее блюдо"));
    }


    // findAll
    @Test
    void testFindAll() {
        // Arrange
        repository.save(RecipeEntity.builder().name("Борщ").calories(150).build());
        repository.save(RecipeEntity.builder().name("Салат").calories(80).build());

        // Act
        List<RecipeEntity> response = service.findAll();

        // Assert
        assertNotNull(response);
        assertEquals(2, response.size());
        assertTrue(response.stream().anyMatch(e -> e.getName().equals("Борщ")));
        assertTrue(response.stream().anyMatch(e -> e.getName().equals("Салат")));
    }

    @Test
    void testFindAllWithEmptyRepository() {
        assertThrows(NotFoundException.class, () -> service.findAll());
    }


    // save
    @Test
    void testSave() {
        // Act
        int id = service.save("Новый рецепт", 200);

        // Assert
        assertTrue(id > 0);
        RecipeEntity saved = repository.findById(id).orElse(null);
        assertNotNull(saved);
        assertEquals("Новый рецепт", saved.getName());
        assertEquals(200, saved.getCalories());
    }


    // update
    @Test
    void testUpdate() {
        // Arrange
        RecipeEntity saved = repository.save(
                RecipeEntity.builder().name("Старое").calories(100).build()
        );

        RecipeEntity updated = RecipeEntity.builder()
                .id(saved.getId())
                .name("Новое")
                .calories(300)
                .build();

        // Act
        service.update(updated);

        // Assert
        RecipeEntity reloaded = repository.findById(saved.getId()).orElseThrow();
        assertEquals("Новое", reloaded.getName());
        assertEquals(300, reloaded.getCalories());
    }

    @Test
    void testUpdateWithNonExistingId() {
        RecipeEntity ghost = RecipeEntity.builder()
                .id(999_999).name("Нет").calories(0).build();

        assertThrows(NotFoundException.class, () -> service.update(ghost));
    }


    // deleteById
    @Test
    void testDeleteById() {
        // Arrange
        RecipeEntity saved = repository.save(
                RecipeEntity.builder().name("Удалить").calories(50).build()
        );

        // Act
        service.deleteById(saved.getId());

        // Assert
        assertTrue(repository.findById(saved.getId()).isEmpty());
    }

    @Test
    void testDeleteWithNonExistingId() {
        assertThrows(NotFoundException.class, () -> service.deleteById(999_999));
    }
}