package com.bu.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import com.bu.entity.Inquiry;
import com.bu.entity.User;

public interface RepoInquiry extends JpaRepository<Inquiry, Long> {
	List<Inquiry> findByUser(User user);

    @Transactional
    void deleteByUser(User user);
}
