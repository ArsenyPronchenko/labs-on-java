package com.pronchenko.labs.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRecipeRequest {

    @NotBlank(message = "Название не должно быть пустым")
    @Size(max = 255)
    private String name;

    @Min(value = 0, message = "Калорийность не может быть отрицательной")
    private int calories;
}