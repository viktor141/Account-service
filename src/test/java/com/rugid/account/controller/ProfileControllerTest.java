package com.rugid.account.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rugid.account.dto.UserDto;
import com.rugid.account.security.JwtTokenProvider;
import com.rugid.account.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
@Import(ProfileControllerTest.TestSecurityConfig.class)
@DisplayName("Profile Controller Tests")
class ProfileControllerTest {

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @TestConfiguration
    @EnableWebSecurity
    @EnableMethodSecurity(prePostEnabled = true)
    static class TestSecurityConfig {
        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authz -> authz
                    .anyRequest().authenticated()
                )
                .build();
        }
    }

    @Test
    @WithMockUser(authorities = "SCOPE_PROFILE:MODIFY_BASIC")
    @DisplayName("Should return current user ID")
    void shouldReturnCurrentUserId() throws Exception {
        when(userService.getCurrentUserId()).thenReturn(123L);

        mockMvc.perform(get("/api/profile/current-user-id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(123));
    }

    @Test
    @WithMockUser(authorities = "SCOPE_PROFILE:MODIFY_BASIC")
    @DisplayName("Should return current user info")
    void shouldReturnCurrentUserInfo() throws Exception {
        var userInfo = new UserDto.UserInfo(1L, "testuser", List.of("SCOPE_PROFILE:MODIFY_BASIC"));
        when(userService.getCurrentUserInfo()).thenReturn(userInfo);

        mockMvc.perform(get("/api/profile/current-user-info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @WithMockUser(authorities = "SCOPE_PROFILE:MODIFY_BASIC")
    @DisplayName("Should update profile successfully")
    void shouldUpdateProfileSuccessfully() throws Exception {
        var profileRequest = new UserDto.ProfileRequest("John", "Doe", "john@example.com");
        var profileResponse = new UserDto.ProfileResponse(
            1L, "testuser", "John", "Doe", "john@example.com", Instant.now());

        when(userService.updateProfile(any(UserDto.ProfileRequest.class)))
            .thenReturn(profileResponse);

        mockMvc.perform(put("/api/profile/modify-basic")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(profileRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.firstName").value("John"))
                .andExpect(jsonPath("$.data.lastName").value("Doe"));
    }

    @Test
    @DisplayName("Should return 403 when not authenticated")
    void shouldReturn403WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/profile/current-user-id"))
                .andExpect(status().isForbidden());
    }
    

}