package com.fairoptima.identity.repository;

import com.fairoptima.identity.entity.AppUser;

import java.util.Optional;

public interface UserRepository {
    void save(AppUser user);
    Optional<AppUser> findWithRolesByUsername(String username);
}
