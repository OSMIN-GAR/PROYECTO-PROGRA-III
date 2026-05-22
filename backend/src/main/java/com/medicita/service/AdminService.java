package com.medicita.service;

import com.medicita.dto.response.*;
import com.medicita.entity.Specialty;
import com.medicita.entity.User;
import com.medicita.enums.AppointmentStatus;
import com.medicita.enums.UserRole;
import com.medicita.exception.BadRequestException;
import com.medicita.exception.ResourceNotFoundException;
import com.medicita.repository.AppointmentRepository;
import com.medicita.repository.SpecialtyRepository;
import com.medicita.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final SpecialtyRepository specialtyRepository;

    public AdminStatsResponse getStats() {
        long totalUsers = userRepository.count();
        long totalDoctors = userRepository.countByRole(UserRole.DOCTOR);
        long totalPatients = userRepository.countByRole(UserRole.PATIENT);
        long totalAppointments = appointmentRepository.count();
        long todayAppointments = appointmentRepository.countTodayAppointments();
        long pendingAppointments = appointmentRepository.countByStatus(AppointmentStatus.PENDING);
        BigDecimal revenue = appointmentRepository.sumRevenueThisMonth();

        return AdminStatsResponse.builder()
                .totalUsers(totalUsers)
                .totalDoctors(totalDoctors)
                .totalPatients(totalPatients)
                .totalAppointments(totalAppointments)
                .todayAppointments(todayAppointments)
                .pendingAppointments(pendingAppointments)
                .revenue(revenue != null ? revenue : BigDecimal.ZERO)
                .build();
    }

    public PageResponse<UserResponse> getUsers(String role, String search, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> result;

        if (role != null && !role.isBlank()) {
            UserRole userRole = UserRole.valueOf(role.toUpperCase());
            if (search != null && !search.isBlank()) {
                result = userRepository.findByRoleAndSearch(userRole, search, pageable);
            } else {
                result = userRepository.findByRole(userRole, pageable);
            }
        } else if (search != null && !search.isBlank()) {
            result = userRepository.findBySearch(search, pageable);
        } else {
            result = userRepository.findAll(pageable);
        }

        List<UserResponse> content = result.getContent().stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());

        return PageResponse.<UserResponse>builder()
                .data(content)
                .page(result.getNumber())
                .limit(result.getSize())
                .total(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    @Transactional
    public UserResponse toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        user.setActive(!user.isActive());
        userRepository.save(user);
        return UserResponse.from(user);
    }

    public PageResponse<DoctorResponse> getDoctors(String search, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> result;

        if (search != null && !search.isBlank()) {
            result = userRepository.findByRoleAndSearch(UserRole.DOCTOR, search, pageable);
        } else {
            result = userRepository.findByRole(UserRole.DOCTOR, pageable);
        }

        List<DoctorResponse> content = result.getContent().stream()
                .map(u -> DoctorResponse.from(u, u.getDoctorProfile()))
                .collect(Collectors.toList());

        return PageResponse.<DoctorResponse>builder()
                .data(content)
                .page(result.getNumber())
                .limit(result.getSize())
                .total(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    @Transactional
    public DoctorResponse approveDoctor(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));
        if (user.getDoctorProfile() == null) {
            throw new BadRequestException("El usuario no tiene perfil de doctor");
        }
        user.getDoctorProfile().setApproved(true);
        userRepository.save(user);
        return DoctorResponse.from(user, user.getDoctorProfile());
    }

    public List<Specialty> getSpecialties() {
        return specialtyRepository.findAll();
    }

    @Transactional
    public Specialty createSpecialty(Map<String, String> body) {
        String name = body.get("name");
        if (name == null || name.isBlank()) {
            throw new BadRequestException("El nombre de la especialidad es requerido");
        }
        if (specialtyRepository.existsByName(name)) {
            throw new BadRequestException("La especialidad ya existe");
        }
        return specialtyRepository.save(Specialty.builder()
                .name(name)
                .description(body.get("description"))
                .icon(body.get("icon"))
                .color(body.get("color"))
                .build());
    }

    @Transactional
    public void deleteSpecialty(Long id) {
        if (!specialtyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Especialidad no encontrada");
        }
        specialtyRepository.deleteById(id);
    }
}
