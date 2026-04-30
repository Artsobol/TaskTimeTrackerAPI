package io.github.artsobol.tasktimetrackerapi.feature.user.repository;

import io.github.artsobol.tasktimetrackerapi.feature.user.entity.User;
import io.github.artsobol.tasktimetrackerapi.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@DisplayName("UserRepository integration tests")
class UserRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("insert + selectById should persist user")
    void insertAndSelectById_shouldWork() {
        User user = User.create("john", "john@example.com", "hash");

        int inserted = userRepository.insert(user);
        assertThat(inserted).isEqualTo(1);
        assertThat(user.getId()).isNotNull();

        User loaded = userRepository.selectById(user.getId());
        assertThat(loaded).isNotNull();
        assertThat(loaded.getUsername()).isEqualTo("john");
        assertThat(loaded.getEmail()).isEqualTo("john@example.com");
        assertThat(loaded.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("selectByUsername/selectByEmail should find user")
    void selectByUsernameAndEmail_shouldWork() {
        User user = User.create("john", "john@example.com", "hash");
        userRepository.insert(user);

        User byUsername = userRepository.selectByUsername("john");
        assertThat(byUsername).isNotNull();
        assertThat(byUsername.getId()).isEqualTo(user.getId());

        User byEmail = userRepository.selectByEmail("john@example.com");
        assertThat(byEmail).isNotNull();
        assertThat(byEmail.getId()).isEqualTo(user.getId());
    }
}

