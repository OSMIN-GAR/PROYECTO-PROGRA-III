package com.medicita.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorStatsResponse {
    private long totalPatients;
    private long totalAppointments;
    private long todayAppointments;
    private long pendingAppointments;
    private long completedThisMonth;
    private double rating;
}
