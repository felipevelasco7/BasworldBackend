package com.basworld_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DepotDTO {

    private Long id;

    @NotBlank(message = "Depot name is required")
    private String name;

    private String location;

    @NotNull(message = "Country is required")
    private Long countryId;
}
