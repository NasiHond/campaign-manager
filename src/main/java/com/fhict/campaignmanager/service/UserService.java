package com.fhict.campaignmanager.service;

import com.fhict.campaignmanager.domain.User;
import com.fhict.campaignmanager.dto.CreateUserRequest;
import com.fhict.campaignmanager.dto.UpdateUserRequest;
import com.fhict.campaignmanager.repository.UserRepository;
import com.fhict.campaignmanager.mapper.DomainEntityMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.fhict.campaignmanager.exception.ResourceNotFoundException;

@Service
public class UserService implements IUserService
{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User createUser(CreateUserRequest createUserRequest) {
        User user = User.builder()
                .username(createUserRequest.getUsername())
                .email(createUserRequest.getEmail())
                .password(createUserRequest.getPassword())
                .build();
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return DomainEntityMapper.toDomain(userRepository.save(DomainEntityMapper.toEntity(user)));
    }

    public User getUser(int id) {
        return DomainEntityMapper.toDomain(userRepository.findById(id).orElse(null));
    }

    public User getUserById(int id) {
        User user = DomainEntityMapper.toDomain(userRepository.findById(id).orElse(null));
        if (user == null) {
            throw new ResourceNotFoundException("User not found.");
        }
        return user;
    }

    public User getUserByUsername(String username) {
        return DomainEntityMapper.toDomain(userRepository.findByUsername(username));
    }

    public User getUserByEmail(String email) {
        return DomainEntityMapper.toDomain(userRepository.findByEmail(email));
    }

    public User updateUser(int id, UpdateUserRequest updateUserRequest) {
        User user = DomainEntityMapper.toDomain(userRepository.findById(id).orElse(null));
        if (user == null) {
            return null;
        }
        user.setUsername(updateUserRequest.getUsername());
        user.setEmail(updateUserRequest.getEmail());
        return DomainEntityMapper.toDomain(userRepository.save(DomainEntityMapper.toEntity(user)));
    }

    public void deleteUser(int id) {
        userRepository.deleteById(id);
    }

    public boolean checkUsername(String username) {

        return false;
    }

    public boolean checkEmail(String email) {
        return false;
    }

    public boolean checkPassword(String password) {
        return false;
    }
}
