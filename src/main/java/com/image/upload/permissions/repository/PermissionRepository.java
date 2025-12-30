package com.image.upload.permissions.repository;

import com.image.upload.permissions.entity.Permissions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface PermissionRepository extends JpaRepository<Permissions, Long> {

    List<Permissions> findByNameContainingIgnoreCase(String name);

    Optional<Permissions> findByName(String name);

    List<Permissions> findByNameIn(List<String> names);
}
