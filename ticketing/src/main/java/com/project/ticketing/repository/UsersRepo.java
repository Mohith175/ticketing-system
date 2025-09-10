package com.project.ticketing.repository;

import com.project.ticketing.entity.User;
import com.project.ticketing.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsersRepo extends JpaRepository<User, Long> {

    User findByEmail(String email);

    List<User> findAllByRole(Role role);

    List<User> findAllByRoleAndIdNot(Role role, Long excludeId);
}
