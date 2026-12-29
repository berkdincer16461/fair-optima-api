package com.fairoptima.identity.repository.impl;

import com.fairoptima.identity.entity.AppUser;
import com.fairoptima.identity.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.orm.jpa.SharedEntityManagerCreator;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final EntityManager entityManager;

    public UserRepositoryImpl(EntityManagerFactory emf) {
        this.entityManager = SharedEntityManagerCreator.createSharedEntityManager(emf);
    }

    @Override
    public void save(AppUser user) {
        entityManager.persist(user);
    }

    // Rol ve yetkiler token'a yazılacağı için aynı sorguda yüklenir
    @Override
    public Optional<AppUser> findWithRolesByUsername(String username) {
        return entityManager.createQuery(
                        "SELECT u FROM AppUser u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.permissions " +
                        "WHERE u.username = :username", AppUser.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }
}
