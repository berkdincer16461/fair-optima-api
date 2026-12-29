package com.fairoptima.repository;

import com.fairoptima.entity.Company;
import java.util.List;
import java.util.Optional;

public interface CompanyRepository {
    Company save(Company company);
    /** ownerSubject null ise sahip kısıtı uygulanmaz. */
    Optional<Company> findAccessibleById(Long id, String ownerSubject);
    /** sector ve ownerSubject isteğe bağlıdır; null olan ölçüt uygulanmaz. */
    List<Company> search(String sector, String ownerSubject);
    Company update(Company company);
    void delete(Company company);
    List<Company> findByOwnerSubject(String ownerSubject);
    Optional<Company> findByTaxNumber(String taxNumber);
}