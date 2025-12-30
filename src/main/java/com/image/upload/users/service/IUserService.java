package com.image.upload.users.service;

import com.image.upload.common.pagination.PageResponse;
import com.image.upload.users.dto.UserDto;

public interface IUserService {
    PageResponse<UserDto> getProfileUsers(Long UserId);
}
