package com.image.upload.roles.repository;

import com.image.upload.common.Enum.RoleEnums;
import com.image.upload.roles.entity.Roles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Roles, Long> {

    boolean existsByName(RoleEnums name);

    @Query("SELECT r FROM Roles r WHERE LOWER(r.name) = LOWER(:name)")
    List<Roles> findByNameContainingIgnoreCase(String name);

    List<Roles> findByNameIn(List<String> names);
}
