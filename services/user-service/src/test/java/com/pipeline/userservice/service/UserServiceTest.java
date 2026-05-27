package com.pipeline.userservice.service;

import com.pipeline.userservice.dto.UserDTO;
import com.pipeline.userservice.exception.UserNotFoundException;
import com.pipeline.userservice.model.User;
import com.pipeline.userservice.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    public void testGetUserById_Success() {
        User user = User.builder()
                .id(1L)
                .username("john_doe")
                .email("john@example.com")
                .password("encoded_pass")
                .role("ROLE_USER")
                .build();

        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserDTO result = userService.getUserById(1L);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("john_doe", result.getUsername());
        Assertions.assertEquals("john@example.com", result.getEmail());
    }

    @Test
    public void testGetUserById_NotFound() {
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThrows(UserNotFoundException.class, () -> {
            userService.getUserById(1L);
        });
    }

    @Test
    public void testUpdateUser_Success() {
        User user = User.builder()
                .id(1L)
                .username("john_doe")
                .email("john@example.com")
                .password("encoded_pass")
                .role("ROLE_USER")
                .build();

        UserDTO updateDTO = UserDTO.builder()
                .email("updated@example.com")
                .role("ROLE_ADMIN")
                .build();

        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        Mockito.when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDTO result = userService.updateUser(1L, updateDTO);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("updated@example.com", result.getEmail());
        Assertions.assertEquals("ROLE_ADMIN", result.getRole());
    }
}
