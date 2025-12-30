package com.image.upload.roles.dto;

import com.image.upload.common.Enum.RoleEnums;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RoleUpsertDto {

    @NotNull(message = "El nombre del rol no puede ser nulo")
    private RoleEnums name;

    @NotEmpty(message = "Debe asignar al menos un permiso al rol")
    private List<String> permissions;
}
