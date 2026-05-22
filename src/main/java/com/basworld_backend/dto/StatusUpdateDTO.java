package com.basworld_backend.dto;

import com.basworld_backend.entity.enums.Status;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StatusUpdateDTO {

    @NotNull
    private Status status;

}
