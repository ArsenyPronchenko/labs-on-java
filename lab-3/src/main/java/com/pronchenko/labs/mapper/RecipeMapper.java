package com.pronchenko.labs.mapper;

import com.pronchenko.labs.dto.Recipe;
import com.pronchenko.labs.entity.RecipeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;


@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RecipeMapper {

    Recipe toDto(RecipeEntity entity);

}