package com.image.upload.users.service;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.exception.ResourceNotFoundException;
import com.image.upload.users.dto.UserDto;
import com.image.upload.users.entity.Users;
import com.image.upload.users.mapper.UserMapper;
import com.image.upload.users.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserServiceImplement implements IUserService {
    private final UserRepository userRepository;

    @Override
    public PageResponse<UserDto> getProfileUsers(Long UserId) {
        Users user = userRepository.findById(UserId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + UserId));
        UserDto response = UserMapper.toDto(user);
        return PageResponse.single(
                response,
                200,
                "Perfil de usuario obtenido exitosamente"
        );
    }
}
