package com.github.diszexuf.springcachedemo.repository;

import com.github.diszexuf.springcachedemo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
