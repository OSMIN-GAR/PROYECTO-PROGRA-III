package com.medicita.controller;

import com.medicita.dto.response.ApiResponse;
import com.medicita.entity.Specialty;
import com.medicita.repository.SpecialtyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/specialties")
@RequiredArgsConstructor
public class SpecialtyController {

    private final SpecialtyRepository specialtyRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Specialty>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(specialtyRepository.findAll()));
    }
}
