package com.github.diszexuf.springcachedemo.service;

import com.github.diszexuf.springcachedemo.repository.UserRepository;
import com.github.diszexuf.springcachedemo.model.User;
import com.github.diszexuf.springcachedemo.web.dto.UserDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@CacheConfig(cacheManager = "redisCacheManager")
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;

    @Cacheable("users")
    public List<UserDto> findAll() {
        log.info("Find all users");
        return userRepository.findAll().stream().map(UserDto::from).toList();
    }

    @Cacheable(value = "userById", key = "#id")
    public UserDto findById(Long id) {
        log.info("Find user by id: {}", id);
        return userRepository.findById(id)
                .map(UserDto::from)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @CacheEvict(value = "users", allEntries = true)
    public UserDto save(User user) {
        log.info("Save user: {}", user);
        var createUser = userRepository.save(user);
        return UserDto.from(createUser);
    }

    @Caching(evict = {
            @CacheEvict(value = "users", allEntries = true),
            @CacheEvict(value = "userById", key = "#id")
    })
    public UserDto update(Long id, User user) {
        log.info("Update user: {}. Id: {}", user, id);
        user.setId(id);
        return save(user);
    }

    @Caching(evict = {
            @CacheEvict(value = "users", allEntries = true),
            @CacheEvict(value = "userById", key = "#id")
    })
    public void deleteById(Long id) {
        log.info("Delete user by id: {}", id);
        userRepository.deleteById(id);
    }
}
