package org.botnicholas.projects.rediscrud.repositories;

import org.botnicholas.projects.rediscrud.repositories.entity.UserEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends CrudRepository<UserEntity, String> {
}
