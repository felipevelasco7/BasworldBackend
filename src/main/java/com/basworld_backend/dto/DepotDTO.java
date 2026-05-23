package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DepotDTO {

    private Long id;

    @NotBlank(message = "Depot name is required")
    private String name;

    private String location;

    private String address;

    private String description;

    @NotNull(message = "Country is required")
    private Long countryId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private boolean active;

    private Status status;
}
