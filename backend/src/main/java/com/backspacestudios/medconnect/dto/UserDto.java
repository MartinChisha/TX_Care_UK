package com.backspacestudios.medconnect.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import lombok.Data;


@Data
public class UserDto {
    private UUID userId;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private LocalDate dateOfBirth;
    private Boolean isActive;
    private String role;  // Change this to String
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
