package com.fairoptima.repository.impl;

import com.fairoptima.entity.Company;
import com.fairoptima.repository.CompanyRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.orm.jpa.SharedEntityManagerCreator;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CompanyRepositoryImpl implements CompanyRepository {

    private final EntityManager em;

    public CompanyRepositoryImpl(EntityManagerFactory emf) {
        this.em = SharedEntityManagerCreator.createSharedEntityManager(emf);
    }

    @Override
    public Company save(Company company) {
        em.persist(company);
        return company;
    }

    @Override
    public Optional<Company> findAccessibleById(Long id, String ownerSubject) {
        return em.createQuery("SELECT c FROM Company c WHERE c.id = :id " +
                        "AND (:owner IS NULL OR c.ownerSubject = :owner)", Company.class)
                .setParameter("id", id)
                .setParameter("owner", ownerSubject)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<Company> search(String sector, String ownerSubject) {
        return em.createQuery("SELECT c FROM Company c WHERE (:sector IS NULL OR LOWER(c.sector) = LOWER(:sector)) " +
                        "AND (:owner IS NULL OR c.ownerSubject = :owner) ORDER BY c.id", Company.class)
                .setParameter("sector", sector)
                .setParameter("owner", ownerSubject)
                .getResultList();
    }

    @Override
    public Company update(Company company) {
        return em.merge(company);
    }

    @Override
    public void delete(Company company) {
        em.remove(em.contains(company) ? company : em.merge(company));
    }

    @Override
    public Optional<Company> findByTaxNumber(String taxNumber) {
        return em.createQuery("SELECT c FROM Company c JOIN FETCH c.profile p WHERE p.taxNumber = :taxNumber", Company.class)
                .setParameter("taxNumber", taxNumber)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<Company> findByOwnerSubject(String ownerSubject) {
        return em.createQuery("SELECT c FROM Company c WHERE c.ownerSubject = :owner ORDER BY c.id", Company.class)
                .setParameter("owner", ownerSubject)
                .getResultList();
    }
}
