package com.example.project2.service;

import com.example.project2.entity.CustomerProfile;
import com.example.project2.entity.User;

public interface CustomerProfileService {
    CustomerProfile findByUser(User user);
}
