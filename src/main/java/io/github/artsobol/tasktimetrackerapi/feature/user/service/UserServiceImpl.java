package io.github.artsobol.tasktimetrackerapi.feature.user.service;

import io.github.artsobol.tasktimetrackerapi.exception.http.ConflictException;
import io.github.artsobol.tasktimetrackerapi.exception.http.NotFoundException;
import io.github.artsobol.tasktimetrackerapi.feature.user.dto.request.CreateUserRequest;
import io.github.artsobol.tasktimetrackerapi.feature.user.entity.Role;
import io.github.artsobol.tasktimetrackerapi.feature.user.entity.User;
import io.github.artsobol.tasktimetrackerapi.feature.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService, UserFinder {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public User createUser(CreateUserRequest request) {
        log.info("Creating user username={}", request.username());
        ensureUniqueUsername(request.username());
        ensureUniqueEmail(request.email());

        User entity = User.create(request.username(), request.email(), request.passwordHash());
        entity.changeRole(Role.USER);
        userRepository.insert(entity);
        // re-fetch to populate DB-generated fields (createdAt/updatedAt)
        entity = userRepository.selectById(entity.getId());

        log.info("User created userId={} username={}", entity.getId(), entity.getUsername());
        return entity;
    }

    @Override
    public User findByIdOrThrow(Long userId) {
        log.debug("Fetching user userId={}", userId);
        User user = userRepository.selectById(userId);
        if (user == null) throw new NotFoundException("user.not.found");
        return user;
    }

    @Override
    public User findByEmailOrThrow(String email) {
        log.debug("Fetching user email={}", email);
        User user = userRepository.selectByEmail(email);
        if (user == null) throw new NotFoundException("user.not.found");
        return user;
    }

    @Override
    public User findByUsername(String username) {
        log.debug("Fetching user username={}", username);
        User user = userRepository.selectByUsername(username);
        if (user == null) throw new NotFoundException("user.not.found");
        return user;
    }

    private void ensureUniqueUsername(String username) {
        log.debug("Checking user uniqueness username={}", username);
        if (userRepository.selectByUsername(username) != null) {
            throw new ConflictException("user.username.exists");
        }
    }

    private void ensureUniqueEmail(String email) {
        log.debug("Checking user uniqueness userEmail={}", email);
        if (userRepository.selectByEmail(email) != null) {
            throw new ConflictException("user.email.exists");
        }
    }
}
