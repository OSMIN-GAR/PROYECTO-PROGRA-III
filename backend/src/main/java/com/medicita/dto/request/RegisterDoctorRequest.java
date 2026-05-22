package com.medicita.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDoctorRequest {
    @NotBlank @Size(min = 2)
    private String firstName;

    @NotBlank @Size(min = 2)
    private String lastName;

    @NotBlank @Email
    private String email;

    @NotBlank @Size(min = 8)
    private String password;

    private String confirmPassword;

    @NotBlank
    private String specialty;

    @NotBlank
    private String licenseNumber;

    private Integer experience;

    private String phone;

    private String education;

    private String bio;

    private Double consultationFee;
}
