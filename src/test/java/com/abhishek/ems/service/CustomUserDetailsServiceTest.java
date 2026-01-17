package com.abhishek.ems.service;

import com.abhishek.ems.entity.Employee;
import com.abhishek.ems.entity.User;
import com.abhishek.ems.enums.UserRole;
import com.abhishek.ems.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private User adminUser;
    private User regularUser;
    private User disabledUser;

    @BeforeEach
    void setUp() {
        // Admin user
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("admin");
        adminUser.setPassword("$2a$10$encodedPassword");
        adminUser.setRole(UserRole.ADMIN);
        adminUser.setEnabled(true);

        // Regular user with employee link
        regularUser = new User();
        regularUser.setId(2L);
        regularUser.setUsername("user");
        regularUser.setPassword("$2a$10$encodedPassword2");
        regularUser.setRole(UserRole.USER);
        regularUser.setEnabled(true);

        Employee employee = new Employee();
        employee.setId(1L);
        employee.setFullName("John Doe");
        regularUser.setEmployee(employee);

        // Disabled user
        disabledUser = new User();
        disabledUser.setId(3L);
        disabledUser.setUsername("disabled");
        disabledUser.setPassword("$2a$10$encodedPassword3");
        disabledUser.setRole(UserRole.USER);
        disabledUser.setEnabled(false);
    }

    @Test
    void loadUserByUsername_WhenAdminUserExists_ShouldReturnAdminUserDetails() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("admin");

        assertNotNull(userDetails);
        assertEquals("admin", userDetails.getUsername());
        assertEquals("$2a$10$encodedPassword", userDetails.getPassword());
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN")));

        verify(userRepository, times(1)).findByUsername("admin");
    }

    @Test
    void loadUserByUsername_WhenRegularUserExists_ShouldReturnUserDetails() {
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(regularUser));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("user");

        assertNotNull(userDetails);
        assertEquals("user", userDetails.getUsername());
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_USER")));

        verify(userRepository, times(1)).findByUsername("user");
    }

    @Test
    void loadUserByUsername_WhenUserNotFound_ShouldThrowUsernameNotFoundException() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("nonexistent"));

        assertTrue(exception.getMessage().contains("User not found: nonexistent"));
        verify(userRepository, times(1)).findByUsername("nonexistent");
    }

    @Test
    void loadUserByUsername_WhenUserDisabled_ShouldReturnDisabledUserDetails() {
        when(userRepository.findByUsername("disabled")).thenReturn(Optional.of(disabledUser));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("disabled");

        assertNotNull(userDetails);
        assertEquals("disabled", userDetails.getUsername());
        assertFalse(userDetails.isEnabled());
        assertTrue(userDetails.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_USER")));

        verify(userRepository, times(1)).findByUsername("disabled");
    }

    @Test
    void loadUserByUsername_WhenEmptyUsername_ShouldThrowException() {
        when(userRepository.findByUsername("")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> customUserDetailsService.loadUserByUsername(""));
    }

    @Test
    void loadUserByUsername_WhenNullUsername_ShouldThrowException() {
        when(userRepository.findByUsername(null)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> customUserDetailsService.loadUserByUsername(null));
    }
}
