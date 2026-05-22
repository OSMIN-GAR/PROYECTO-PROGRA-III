package com.medicita.controller;

import com.medicita.dto.response.*;
import com.medicita.entity.Specialty;
import com.medicita.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getStats()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getUsers(role, search, page, size)));
    }

    @PatchMapping("/users/{id}/toggle-status")
    public ResponseEntity<ApiResponse<UserResponse>> toggleUserStatus(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.toggleUserStatus(id)));
    }

    @GetMapping("/doctors")
    public ResponseEntity<ApiResponse<PageResponse<DoctorResponse>>> getDoctors(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDoctors(search, page, size)));
    }

    @PatchMapping("/doctors/{id}/approve")
    public ResponseEntity<ApiResponse<DoctorResponse>> approveDoctor(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.approveDoctor(id)));
    }

    @GetMapping("/specialties")
    public ResponseEntity<ApiResponse<List<Specialty>>> getSpecialties() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getSpecialties()));
    }

    @PostMapping("/specialties")
    public ResponseEntity<ApiResponse<Specialty>> createSpecialty(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.createSpecialty(body)));
    }

    @DeleteMapping("/specialties/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSpecialty(@PathVariable Long id) {
        adminService.deleteSpecialty(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Especialidad eliminada"));
    }
}
