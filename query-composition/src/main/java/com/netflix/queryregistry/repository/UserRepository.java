package com.netflix.queryregistry.repository;

import com.netflix.queryregistry.model.User;

import java.util.List;

public interface UserRepository {
    List<User> findByEmail(String email);
    List<User> activeInLastNDays(int days);
}
