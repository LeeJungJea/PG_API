package com.pgApi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pgApi.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
}
