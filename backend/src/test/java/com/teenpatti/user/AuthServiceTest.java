
package com.teenpatti.user;

import com.teenpatti.config.JwtService;
import com.teenpatti.wallet.Wallet;
import com.teenpatti.wallet.WalletRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = new RegisterRequest(
                "player123",
                "player123@example.com",
                "password123"
        );

        when(userRepository.existsByUsername("player123"))
                .thenReturn(false);

        when(userRepository.existsByEmail("player123@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User registeredUser = authService.register(request);

        assertNotNull(registeredUser);
        assertEquals("player123", registeredUser.getUsername());
        assertEquals("player123@example.com", registeredUser.getEmail());
        assertEquals(UserStatus.ACTIVE, registeredUser.getStatus());

        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
        verify(walletRepository).save(any(Wallet.class));
    }

    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExists() {

        RegisterRequest request = new RegisterRequest(
                "player123",
                "different@example.com",
                "password123"
        );

        when(userRepository.existsByUsername("player123"))
                .thenReturn(true);

        assertThrows(
                DuplicateAccountException.class,
                () -> authService.register(request)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(walletRepository);
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        RegisterRequest request = new RegisterRequest(
                "player456",
                "player123@example.com",
                "password123"
        );

        when(userRepository.existsByUsername("player456"))
                .thenReturn(false);

        when(userRepository.existsByEmail("player123@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateAccountException.class,
                () -> authService.register(request)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(walletRepository);
    }

    @Test
    void shouldLoginUserSuccessfully() {

        LoginRequest request = new LoginRequest(
                "player123",
                "password123"
        );

        UserDetails userDetails =
                org.springframework.security.core.userdetails.User
                        .withUsername("player123")
                        .password("hashedPassword")
                        .authorities("ROLE_USER")
                        .build();

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenReturn(authentication);

        when(jwtService.generateToken(userDetails))
                .thenReturn("mock-jwt-token");

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mock-jwt-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900, response.expiresIn());

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));

        verify(jwtService).generateToken(userDetails);
    }

    @Test
    void shouldThrowExceptionWhenLoginCredentialsAreInvalid() {

        LoginRequest request = new LoginRequest(
                "player123",
                "wrongpassword"
        );

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenThrow(
                new BadCredentialsException("Invalid credentials")
        );

        assertThrows(
                AuthenticationException.class,
                () -> authService.login(request)
        );

        verify(jwtService, never()).generateToken(any(UserDetails.class));
    }
}
