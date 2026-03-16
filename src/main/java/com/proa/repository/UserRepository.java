package com.proa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.proa.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
}
