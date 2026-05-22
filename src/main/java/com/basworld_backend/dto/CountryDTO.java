package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.Status;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CountryDTO {
    private Long id;

    @NotBlank(message = "Country name is required")
    private String name;

    @NotBlank(message = "Country code is required")
    private String code;

    private String currency;

    private Status status;
}
