package ru.ormcourse.academy.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.academy.dto.AccountData.NewUser;
import ru.ormcourse.academy.dto.AccountData.ProfileInput;
import ru.ormcourse.academy.dto.AccountData.ProfileView;
import ru.ormcourse.academy.dto.AccountData.UserUpdate;
import ru.ormcourse.academy.dto.AccountData.UserView;
import ru.ormcourse.academy.entity.Profile;
import ru.ormcourse.academy.entity.User;
import ru.ormcourse.academy.repository.ProfileRepository;
import ru.ormcourse.academy.repository.UserRepository;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AccountService {
    private final UserRepository users;
    private final ProfileRepository profiles;
    private final PlatformAccess access;

    AccountService(UserRepository users, ProfileRepository profiles, PlatformAccess access) {
        this.users = users;
        this.profiles = profiles;
        this.access = access;
    }

    @Transactional
    public UserView create(NewUser input) {
        String email = normalized(input.email());
        if (users.findByEmail(email).isPresent()) {
            throw PlatformException.conflict("Пользователь с этим email уже существует.");
        }
        return view(users.save(new User(input.name().strip(), email, input.role())));
    }

    public List<UserView> list() {
        return users.findAll(Sort.by("id")).stream().map(AccountService::view).toList();
    }

    public UserView get(long id) {
        return view(access.user(id));
    }

    @Transactional
    public UserView update(long id, UserUpdate input) {
        User user = access.user(id);
        String email = normalized(input.email());
        if (users.existsByEmailAndIdNot(email, id)) {
            throw PlatformException.conflict("Пользователь с этим email уже существует.");
        }
        user.update(input.name().strip(), email);
        return view(user);
    }

    @Transactional
    public void delete(long id) {
        users.delete(access.user(id));
    }

    public ProfileView profile(long userId) {
        return profileView(profiles.findByUserId(userId)
                .orElseThrow(() -> PlatformException.notFound("Профиль пользователя", userId)));
    }

    @Transactional
    public ProfileView updateProfile(long userId, ProfileInput input) {
        Profile profile = access.user(userId).updateProfile(input.bio(), input.avatarUrl());
        return profileView(profiles.save(profile));
    }

    @Transactional
    public void removeProfile(long userId) {
        User user = access.user(userId);
        if (user.getProfile() == null) {
            throw PlatformException.notFound("Профиль пользователя", userId);
        }
        user.removeProfile();
    }

    private static String normalized(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static UserView view(User user) {
        return new UserView(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    private static ProfileView profileView(Profile profile) {
        return new ProfileView(profile.getId(), profile.getUser().getId(), profile.getBio(), profile.getAvatarUrl());
    }
}
