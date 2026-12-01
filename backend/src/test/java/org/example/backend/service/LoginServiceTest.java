package org.example.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.example.backend.dto.LoginRequestDTO;
import org.example.backend.dto.LoginResponseDTO;
import org.example.backend.model.Role;
import org.example.backend.model.User;
import org.example.backend.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoginServiceTest {

    @Mock
    private IUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JWTService jwtService;

    @InjectMocks
    private LoginService loginService;

    private User user;

    @BeforeEach
    void setUp(){
        user = new User( 1,
                "test@example.com",
                "Test Admin",
                "hashedPassword",
                Role.ADMIN);
    }

    @Test
    void loginSuccess(){
        //arrange
        LoginRequestDTO request = new LoginRequestDTO("test@example.com", "Password123");

        when(userRepository.findByMail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123", "hashedPassword")).thenReturn(true);
        when(jwtService.generateToken("test@example.com", Role.ADMIN)).thenReturn("test-token");

        //act
        LoginResponseDTO response = loginService.login(request);

        //assert
        assertNotNull(response);
        assertEquals("test-token", response.token());
        assertEquals("Test Admin", response.name());
        assertEquals(Role.ADMIN, response.role());

        verify(userRepository, times(1)).findByMail("test@example.com");
        verify(passwordEncoder, times(1)).matches("Password123", "hashedPassword");
        verify(jwtService, times(1)).generateToken("test@example.com", Role.ADMIN);
    }

    @Test
    void loginFail(){ //wrong password
        //arrange
        LoginRequestDTO request = new LoginRequestDTO("test@example.com", "WrongPassword");

        when(userRepository.findByMail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPassword", "hashedPassword")).thenReturn(false);

        //act & assert
        assertThrows(BadCredentialsException.class, () -> loginService.login(request));

        verify(userRepository, times(1)).findByMail("test@example.com");
        verify(passwordEncoder, times(1)).matches("WrongPassword", "hashedPassword");

        verifyNoInteractions(jwtService);
    }
}
