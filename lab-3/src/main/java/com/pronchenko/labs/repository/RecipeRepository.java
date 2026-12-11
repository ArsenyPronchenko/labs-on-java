package com.pronchenko.labs.repository;

import com.pronchenko.labs.entity.RecipeEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RecipeRepository extends CrudRepository<RecipeEntity, Integer> {

    Optional<RecipeEntity> findByName(@Param("name") String name);
}