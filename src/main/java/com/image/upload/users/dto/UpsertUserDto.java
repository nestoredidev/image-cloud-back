package com.image.upload.users.dto;

import com.image.upload.roles.entity.Roles;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpsertUserDto {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 6, max = 50, message = "El nombre de usuario debe tener entre 6 y 50 caracteres")
    String username;

    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    String password;

    @NotBlank(message = "El correo electrónico es obligatorio")
    String email;

    List<String> rol;
}
