package com.smartbank.smartbank.auth.dto;




import java.util.Set;
import java.util.UUID;

public record UserResponse(

    UUID id,

    String fullName,

    String email,

    Set<String> roles

) {}
