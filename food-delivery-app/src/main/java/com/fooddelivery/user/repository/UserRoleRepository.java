package com.fooddelivery.user.repository;

import com.fooddelivery.user.entity.Role;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    boolean existsByUserAndRole(User user, Role role);

    List<UserRole> findByUser (User user);

}
