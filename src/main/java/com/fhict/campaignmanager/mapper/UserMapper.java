package com.fhict.campaignmanager.mapper;

import com.fhict.campaignmanager.domain.User;
import com.fhict.campaignmanager.domain.Role;
import com.fhict.campaignmanager.dto.UserResponse;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class UserMapper
{
    private UserMapper() {
        /* This utility class should not be instantiated */
    }

    public static UserResponse toUserResponse(User user)
    {
        if (user == null)
        {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
    }

    public static Map<Integer, Role> toUserResponse(Map<User, Role> users)
    {
        if (users == null)
        {
            return Map.of();
        }

        Map<Integer, Role> responses = new LinkedHashMap<>();
        users.forEach((user, role) -> responses.put(user.getId(), role));
        return responses;
    }
}
