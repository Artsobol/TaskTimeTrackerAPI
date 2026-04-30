package io.github.artsobol.tasktimetrackerapi.feature.user.service;

import io.github.artsobol.tasktimetrackerapi.feature.user.dto.request.CreateUserRequest;
import io.github.artsobol.tasktimetrackerapi.feature.user.entity.User;

public interface UserService {

    User createUser(CreateUserRequest request);

    User findByUsername(String username);
}
