package com.plataforma.bff.client;

import com.plataforma.bff.dto.UserDto;
import com.plataforma.bff.dto.AuthPayloadDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class UserClient {

    private final RestTemplate restTemplate;

    @Value("${services.user-service.url}")
    private String userServiceUrl;

    public UserClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public UserDto getUser(String id) {
        return restTemplate.getForObject(userServiceUrl + "/api/users/" + id, UserDto.class);
    }

    public AuthPayloadDto register(String name, String email, String password) {
        Map<String, String> body = Map.of("name", name, "email", email, "password", password);
        var user = restTemplate.postForObject(userServiceUrl + "/api/users/register", body, UserDto.class);
        var auth = restTemplate.postForObject(userServiceUrl + "/api/auth/login",
            Map.of("email", email, "password", password), TokenResponse.class);
        return new AuthPayloadDto(auth.token(), user);
    }

    public AuthPayloadDto login(String email, String password) {
        Map<String, String> body = Map.of("email", email, "password", password);
        var auth = restTemplate.postForObject(userServiceUrl + "/api/auth/login", body, TokenResponse.class);
        var user = restTemplate.getForObject(userServiceUrl + "/api/users/by-email?email=" + email, UserDto.class);
        return new AuthPayloadDto(auth.token(), user);
    }

    public record TokenResponse(String token) {}
}
