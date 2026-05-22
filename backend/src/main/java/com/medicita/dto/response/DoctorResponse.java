package com.medicita.dto.response;

import com.medicita.entity.DoctorProfile;
import com.medicita.entity.User;
import com.medicita.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorResponse {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String avatar;
    private UserRole role;
    private boolean active;
    private LocalDateTime createdAt;

    // Doctor-specific
    private String specialty;
    private String licenseNumber;
    private Integer experience;
    private String education;
    private String bio;
    private BigDecimal consultationFee;
    private Double rating;
    private Integer reviewsCount;
    private List<String> availableDays;
    private AvailableHours availableHours;
    private boolean approved;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AvailableHours {
        private String start;
        private String end;
    }

    public static DoctorResponse from(User user, DoctorProfile profile) {
        DoctorResponse response = DoctorResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();

        if (profile != null) {
            response.setSpecialty(profile.getSpecialty());
            response.setLicenseNumber(profile.getLicenseNumber());
            response.setExperience(profile.getExperience());
            response.setEducation(profile.getEducation());
            response.setBio(profile.getBio());
            response.setConsultationFee(profile.getConsultationFee());
            response.setRating(profile.getRating());
            response.setReviewsCount(profile.getReviewsCount());
            response.setApproved(profile.isApproved());

            if (profile.getAvailableDays() != null && !profile.getAvailableDays().isEmpty()) {
                response.setAvailableDays(Arrays.asList(profile.getAvailableDays().split(",")));
            }

            if (profile.getStartTime() != null) {
                response.setAvailableHours(AvailableHours.builder()
                        .start(profile.getStartTime())
                        .end(profile.getEndTime())
                        .build());
            }
        }

        return response;
    }
}
