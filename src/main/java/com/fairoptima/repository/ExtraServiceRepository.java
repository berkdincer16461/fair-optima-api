package com.fairoptima.repository;

import com.fairoptima.entity.ExtraService;

import java.util.List;
import java.util.Optional;

public interface ExtraServiceRepository {
    ExtraService save(ExtraService extraService);
    Optional<ExtraService> findById(Long id);
    List<ExtraService> findAll();
    ExtraService update(ExtraService extraService);
    void delete(ExtraService extraService);
    Optional<ExtraService> findByName(String name);
    long countReservationsByServiceId(Long id);
}
