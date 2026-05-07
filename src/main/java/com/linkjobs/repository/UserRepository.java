package com.linkjobs.repository;

import com.linkjobs.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByLinkedinSub(String linkedinSub);
    boolean existsByEmail(String email);
}
