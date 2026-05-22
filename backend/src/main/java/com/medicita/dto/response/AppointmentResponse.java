package com.medicita.dto.response;

import com.medicita.entity.Appointment;
import com.medicita.enums.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentResponse {
    private Long id;
    private Long patientId;
    private Long doctorId;
    private String patientName;
    private String doctorName;
    private String doctorSpecialty;
    private String doctorAvatar;
    private String patientAvatar;
    private String date;
    private String time;
    private Integer duration;
    private AppointmentStatus status;
    private String reason;
    private String notes;
    private BigDecimal consultationFee;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AppointmentResponse from(Appointment a) {
        String doctorSpecialty = "";
        if (a.getDoctor().getDoctorProfile() != null) {
            doctorSpecialty = a.getDoctor().getDoctorProfile().getSpecialty();
        }

        return AppointmentResponse.builder()
                .id(a.getId())
                .patientId(a.getPatient().getId())
                .doctorId(a.getDoctor().getId())
                .patientName(a.getPatient().getFirstName() + " " + a.getPatient().getLastName())
                .doctorName(a.getDoctor().getFirstName() + " " + a.getDoctor().getLastName())
                .doctorSpecialty(doctorSpecialty)
                .doctorAvatar(a.getDoctor().getAvatar())
                .patientAvatar(a.getPatient().getAvatar())
                .date(a.getDate().toString())
                .time(a.getTime())
                .duration(a.getDuration())
                .status(a.getStatus())
                .reason(a.getReason())
                .notes(a.getNotes())
                .consultationFee(a.getConsultationFee())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
