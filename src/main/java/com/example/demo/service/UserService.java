package com.example.demo.service;

import com.example.demo.dto.UpdateProfileRequest;
import com.example.demo.dto.UserProfileResponse;
import com.example.demo.entity.User;
import java.util.List;

public interface UserService {
    User create(User entity);
    User getById(Long id);
    List<User> getAll();
    User update(Long id, User entity);
    void delete(Long id);

    UserProfileResponse getProfile(String email);
    UserProfileResponse updateProfile(String email, UpdateProfileRequest request);
}
