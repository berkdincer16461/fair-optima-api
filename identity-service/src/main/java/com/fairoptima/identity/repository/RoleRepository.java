package com.fairoptima.identity.repository;

import com.fairoptima.identity.entity.Permission;
import com.fairoptima.identity.entity.Role;

public interface RoleRepository {
    void save(Permission permission);
    void save(Role role);
    long count();
}
