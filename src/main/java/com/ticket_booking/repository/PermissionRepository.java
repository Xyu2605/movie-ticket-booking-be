package com.ticket_booking.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ticket_booking.entity.Permission;

@Repository 
public interface PermissionRepository extends JpaRepository<Permission, Long>{
    Permission findByCode(String code);
    List<Permission> findAllByCodeIn(Collection<String> codes);
}
