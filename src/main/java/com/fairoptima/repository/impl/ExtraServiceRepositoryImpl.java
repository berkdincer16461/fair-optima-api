package com.fairoptima.repository.impl;

import com.fairoptima.entity.ExtraService;
import com.fairoptima.repository.ExtraServiceRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.orm.jpa.SharedEntityManagerCreator;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ExtraServiceRepositoryImpl implements ExtraServiceRepository {

    private final EntityManager entityManager;

    public ExtraServiceRepositoryImpl(EntityManagerFactory emf) {
        this.entityManager = SharedEntityManagerCreator.createSharedEntityManager(emf);
    }

    @Override
    public ExtraService save(ExtraService extraService) {
        entityManager.persist(extraService);
        return extraService;
    }

    @Override
    public Optional<ExtraService> findById(Long id) {
        return Optional.ofNullable(entityManager.find(ExtraService.class, id));
    }

    @Override
    public List<ExtraService> findAll() {
        return entityManager.createQuery("SELECT s FROM ExtraService s ORDER BY s.id", ExtraService.class)
                .getResultList();
    }

    @Override
    public ExtraService update(ExtraService extraService) {
        return entityManager.merge(extraService);
    }

    @Override
    public void delete(ExtraService extraService) {
        entityManager.remove(entityManager.contains(extraService) ? extraService : entityManager.merge(extraService));
    }

    @Override
    public Optional<ExtraService> findByName(String name) {
        return entityManager.createQuery("SELECT s FROM ExtraService s WHERE s.name = :name", ExtraService.class)
                .setParameter("name", name)
                .getResultStream()
                .findFirst();
    }

    @Override
    public long countReservationsByServiceId(Long id) {
        return entityManager.createQuery(
                        "SELECT COUNT(r) FROM Reservation r JOIN r.extraServices s WHERE s.id = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
    }
}
