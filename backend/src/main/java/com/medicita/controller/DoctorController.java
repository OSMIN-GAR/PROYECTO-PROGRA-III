package com.medicita.controller;

import com.medicita.dto.response.ApiResponse;
import com.medicita.dto.response.DoctorResponse;
import com.medicita.dto.response.DoctorStatsResponse;
import com.medicita.dto.response.PageResponse;
import com.medicita.dto.response.ScheduleResponse;
import com.medicita.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<DoctorResponse>>> getDoctors(
            @RequestParam(required = false) String specialty,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(doctorService.getDoctors(specialty, name, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DoctorResponse>> getDoctorById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(doctorService.getDoctorById(id)));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DoctorStatsResponse>> getStats(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok(doctorService.getStats(userDetails)));
    }

    @GetMapping("/schedule/{doctorId}")
    public ResponseEntity<ApiResponse<ScheduleResponse>> getSchedule(
            @PathVariable Long doctorId,
            @RequestParam(required = false) String date) {
        return ResponseEntity.ok(ApiResponse.ok(doctorService.getSchedule(doctorId, date)));
    }

    @PutMapping("/availability")
    public ResponseEntity<ApiResponse<DoctorResponse>> updateAvailability(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<String> days = (List<String>) body.get("availableDays");
        String startTime = (String) body.get("startTime");
        String endTime = (String) body.get("endTime");
        return ResponseEntity.ok(ApiResponse.ok(
                doctorService.updateAvailability(userDetails, days, startTime, endTime)));
    }
}
