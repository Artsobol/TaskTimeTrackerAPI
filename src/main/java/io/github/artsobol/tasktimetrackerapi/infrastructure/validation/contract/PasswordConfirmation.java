package io.github.artsobol.tasktimetrackerapi.infrastructure.validation.contract;

public interface PasswordConfirmation {
    String password();

    String confirmPassword();
}
