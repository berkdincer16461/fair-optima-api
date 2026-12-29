package com.fairoptima.identity.repository.impl;

import com.fairoptima.identity.entity.Permission;
import com.fairoptima.identity.entity.Role;
import com.fairoptima.identity.repository.RoleRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.orm.jpa.SharedEntityManagerCreator;
import org.springframework.stereotype.Repository;

@Repository
public class RoleRepositoryImpl implements RoleRepository {

    private final EntityManager entityManager;

    public RoleRepositoryImpl(EntityManagerFactory emf) {
        this.entityManager = SharedEntityManagerCreator.createSharedEntityManager(emf);
    }

    @Override
    public void save(Permission permission) {
        entityManager.persist(permission);
    }

    @Override
    public void save(Role role) {
        entityManager.persist(role);
    }

    @Override
    public long count() {
        return entityManager.createQuery("SELECT COUNT(r) FROM Role r", Long.class).getSingleResult();
    }
}
