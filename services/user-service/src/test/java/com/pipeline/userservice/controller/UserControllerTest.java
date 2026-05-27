package com.pipeline.userservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pipeline.userservice.config.JwtAuthenticationFilter;
import com.pipeline.userservice.dto.UserDTO;
import com.pipeline.userservice.service.UserService;
import com.pipeline.userservice.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testGetUserById() throws Exception {
        UserDTO userDTO = UserDTO.builder()
                .id(1L)
                .username("john_doe")
                .email("john@example.com")
                .role("ROLE_USER")
                .build();

        Mockito.when(userService.getUserById(1L)).thenReturn(userDTO);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("john_doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    public void testUpdateUser() throws Exception {
        UserDTO userDTO = UserDTO.builder()
                .email("updated@example.com")
                .role("ROLE_ADMIN")
                .build();

        UserDTO responseDTO = UserDTO.builder()
                .id(1L)
                .username("john_doe")
                .email("updated@example.com")
                .role("ROLE_ADMIN")
                .build();

        Mockito.when(userService.updateUser(eq(1L), any(UserDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(put("/api/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("updated@example.com"))
                .andExpect(jsonPath("$.role").value("ROLE_ADMIN"));
    }
}
