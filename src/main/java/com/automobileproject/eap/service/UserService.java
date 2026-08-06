package com.automobileproject.eap.service;

import com.automobileproject.eap.dto.request.*;
import com.automobileproject.eap.dto.response.*;
import com.automobileproject.eap.entity.User;

import java.util.List;
import java.util.UUID;

public interface UserService {

    UserResponseDTO registerUser(UserRequestDTO dto);

    LoginResponseDTO login(LoginRequestDTO dto);

    UserResponseDTO findByEmail(String email);

    UserResponseDTO findByUsername(String username);

    User getUserByEmail(String email);

    UUID getShopIdByEmail(String email);

    void verifyEmail(String token);

    void requestPasswordReset(String email);

    void resetPassword(String token, String newPassword);

    void validatePasswordResetToken(String token);

    List<EmployeeResponseDTO> getActiveEmployees();

    UserResponseDTO createEmployee(UUID shopId, EmployeeCreateRequestDTO dto);

    List<UserResponseDTO> getShopEmployees(UUID shopId);

    List<UserResponseDTO> getShopCustomers(UUID shopId);

    void toggleUserStatus(UUID userId, UUID shopId);

    UserResponseDTO registerCustomerForShop(UUID shopId, UserRequestDTO dto);

    UserResponseDTO getCurrentUserProfile(String userEmail);

    UserResponseDTO updateUserProfile(String userEmail, UpdateProfileRequestDTO dto);

    void changeUserPassword(String userEmail, ChangePasswordRequestDTO dto);
}
