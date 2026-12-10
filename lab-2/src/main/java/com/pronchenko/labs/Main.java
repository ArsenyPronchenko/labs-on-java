package com.pronchenko.labs;

import com.pronchenko.labs.entity.Recipe;
import com.pronchenko.labs.repository.ConnectionFactory;
import com.pronchenko.labs.repository.DatabaseMigrator;
import com.pronchenko.labs.repository.JdbcRecipeRepository;
import com.pronchenko.labs.repository.PropertiesService;
import com.pronchenko.labs.repository.RecipeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    // 26 Recipe: id (int), name (String), calories (int)

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        PropertiesService properties = new PropertiesService();

        String databaseUrl = properties.get("database.url");
        log.info(databaseUrl);
        String databaseUser = properties.get("database.username");
        log.info(databaseUser);
        String databasePassword = properties.get("database.password");
        log.info(databasePassword);
        String databaseSchema = properties.get("database.schema");
        log.info(databaseSchema);

        ConnectionFactory connectionFactory = new ConnectionFactory(databaseUrl, databaseUser, databasePassword, databaseSchema);
        JdbcRecipeRepository repository = new JdbcRecipeRepository(connectionFactory, databaseSchema, "recipe_table");

        DatabaseMigrator databaseMigrator = new DatabaseMigrator(databaseUrl, databaseUser, databasePassword, databaseSchema);
        databaseMigrator.runMigrations();

        demonstrateCrud(repository);

    }

    private static void demonstrateCrud(RecipeRepository repository) {
        String recipeName = "Recipe " + System.currentTimeMillis();
        Recipe recipe = new Recipe(recipeName, 350);

        int id = repository.save(recipe);
        log.info("save -> id={}", id);

        Recipe foundById = repository.findById(id);
        log.info("findById -> {}", foundById);

        Recipe foundByName = repository.findByField(recipeName);
        log.info("findByName -> {}", foundByName);

        log.info("findAll -> {}", repository.findAll());

        recipe.setCalories(450);
        boolean updated = repository.update(recipe);
        log.info("update -> {}, entity={}", updated, repository.findById(id));

        repository.deleteById(id);
        log.info("deleteById -> findById returns {}", repository.findById(id));
    }
}