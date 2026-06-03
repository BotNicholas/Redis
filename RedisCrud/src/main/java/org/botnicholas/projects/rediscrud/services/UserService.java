package org.botnicholas.projects.rediscrud.services;

import lombok.RequiredArgsConstructor;
import org.botnicholas.projects.rediscrud.repositories.UserRepository;
import org.botnicholas.projects.rediscrud.repositories.entity.UserEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;

    public List<UserEntity> findAll() {
        return StreamSupport.stream(repository.findAll().spliterator(), false).toList();
    }

    public UserEntity findById(final String id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public UserEntity saveUser(final UserEntity user) {
        return repository.save(user);
    }

    public UserEntity updateUser(final String id, final UserEntity user) {
        UserEntity storedUser = repository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getUsername() != null) {
            storedUser.setUsername(user.getUsername());
        }

        if (user.getEmail() != null) {
            storedUser.setEmail(user.getEmail());
        }

        return repository.save(storedUser);
    }

    public UserEntity replaceUser(final String id, final UserEntity user) {
        user.setId(id);
        return repository.save(user);
    }

    public void deleteUserById(final String id) {
        repository.deleteById(id);
    }
}
