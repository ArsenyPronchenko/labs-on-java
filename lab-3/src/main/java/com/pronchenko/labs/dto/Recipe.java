package com.pronchenko.labs.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Основная сущность, с которой происходит работа. Превращается в json
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {

    private Integer id;

    private String name;

    private Integer calories;
}

