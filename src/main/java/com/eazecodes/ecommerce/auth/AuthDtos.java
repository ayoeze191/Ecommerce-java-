package com.eazecodes.ecommerce.auth;
import jakarta.validation.constraints.*;
public final class AuthDtos { private AuthDtos(){} public record RegisterRequest(@NotBlank String fullName,@Email @NotBlank String email,@Size(min=8) String password){} public record LoginRequest(@Email @NotBlank String email,@NotBlank String password){} public record AuthResponse(String accessToken,String tokenType,String email,String fullName,String role){} public record MeResponse(Long id,String email,String fullName,String role){} }
