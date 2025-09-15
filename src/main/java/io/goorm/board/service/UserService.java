package io.goorm.board.service;

import io.goorm.board.dto.LoginDto;
import io.goorm.board.dto.ProfileUpdateDto;
import io.goorm.board.dto.SignupDto;
import io.goorm.board.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {
    
    User signup(SignupDto signupDto);
    
    User authenticate(LoginDto loginDto);
    
    User updateProfile(Long userId, ProfileUpdateDto profileUpdateDto);
    
    User findById(Long userId);
}