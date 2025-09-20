package com.example.project2.service;

import com.example.project2.entity.CustomerProfile;
import com.example.project2.entity.User;
import com.example.project2.repository.CustomerProfileRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerProfileServiceImpl implements CustomerProfileService {

    private final CustomerProfileRepository customerProfileRepository;

    public CustomerProfileServiceImpl(CustomerProfileRepository customerProfileRepository) {
        this.customerProfileRepository = customerProfileRepository;
    }

    @Override
    public CustomerProfile findByUser(User user) {
        return customerProfileRepository.findByUser(user);
    }
}
