package com.bu.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bu.entity.User;

public interface RepoUser extends JpaRepository<User, Long> {
    User findByUsernameAndPassword(String username, String password);
    User findByUsername(String username);
}
