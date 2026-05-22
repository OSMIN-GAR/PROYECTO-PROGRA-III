package com.medicita.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AppointmentRequest {
    @NotNull
    private Long doctorId;

    @NotBlank
    private String date;

    @NotBlank
    private String time;

    @NotBlank
    private String reason;

    private String notes;
}
