package ru.ormcourse.academy.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ru.ormcourse.academy.entity.Role;

public final class AccountData {
    private AccountData() {
    }

    public record NewUser(@NotBlank @Size(max = 160) String name,
                          @NotBlank @Email @Size(max = 254) String email, @NotNull Role role) {
    }

    public record UserUpdate(@NotBlank @Size(max = 160) String name,
                             @NotBlank @Email @Size(max = 254) String email) {
    }

    public record UserView(long id, String name, String email, Role role) {
    }

    public record ProfileInput(@NotNull @Size(max = 4000) String bio,
                               @Size(max = 2048) @Pattern(regexp = "https?://[^\\s]+") String avatarUrl) {
    }

    public record ProfileView(long id, long userId, String bio, String avatarUrl) {
    }
}
