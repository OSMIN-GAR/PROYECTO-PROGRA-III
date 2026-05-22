package com.medicita.service;

import com.medicita.dto.request.AppointmentRequest;
import com.medicita.dto.response.AppointmentResponse;
import com.medicita.dto.response.PageResponse;
import com.medicita.entity.Appointment;
import com.medicita.entity.DoctorProfile;
import com.medicita.entity.User;
import com.medicita.enums.AppointmentStatus;
import com.medicita.exception.BadRequestException;
import com.medicita.exception.ResourceNotFoundException;
import com.medicita.exception.UnauthorizedException;
import com.medicita.repository.AppointmentRepository;
import com.medicita.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    @Transactional
    public AppointmentResponse create(UserDetails userDetails, AppointmentRequest request) {
        User patient = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));

        User doctor = userRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));

        LocalDate date = LocalDate.parse(request.getDate());

        List<Appointment> conflict = appointmentRepository.findByDoctorAndDate(doctor, date).stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED
                        && a.getTime().equals(request.getTime()))
                .collect(Collectors.toList());

        if (!conflict.isEmpty()) {
            throw new BadRequestException("El horario ya está reservado");
        }

        DoctorProfile profile = doctor.getDoctorProfile();
        java.math.BigDecimal fee = profile != null ? profile.getConsultationFee() : null;

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .date(date)
                .time(request.getTime())
                .reason(request.getReason())
                .notes(request.getNotes())
                .consultationFee(fee)
                .status(AppointmentStatus.PENDING)
                .build();

        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    public PageResponse<AppointmentResponse> getMyAppointments(UserDetails userDetails,
                                                                String status,
                                                                int page, int size) {
        User patient = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date"));
        Page<Appointment> result;

        if (status != null && !status.isBlank()) {
            AppointmentStatus appStatus = AppointmentStatus.valueOf(status.toUpperCase());
            result = appointmentRepository.findByPatientAndStatus(patient, appStatus, pageable);
        } else {
            result = appointmentRepository.findByPatient(patient, pageable);
        }

        return toPageResponse(result);
    }

    public PageResponse<AppointmentResponse> getDoctorAppointments(UserDetails userDetails,
                                                                     String status,
                                                                     String dateStr,
                                                                     int page, int size) {
        User doctor = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date"));
        Page<Appointment> result;

        if (dateStr != null && !dateStr.isBlank()) {
            LocalDate date = LocalDate.parse(dateStr);
            if (status != null && !status.isBlank()) {
                result = appointmentRepository.findByDoctorAndDateAndStatus(
                        doctor, date, AppointmentStatus.valueOf(status.toUpperCase()), pageable);
            } else {
                result = appointmentRepository.findByDoctorAndDate(doctor, date, pageable);
            }
        } else if (status != null && !status.isBlank()) {
            result = appointmentRepository.findByDoctorAndStatus(
                    doctor, AppointmentStatus.valueOf(status.toUpperCase()), pageable);
        } else {
            result = appointmentRepository.findByDoctor(doctor, pageable);
        }

        return toPageResponse(result);
    }

    @Transactional
    public AppointmentResponse cancel(UserDetails userDetails, Long id) {
        Appointment appointment = findById(id);
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        boolean isPatient = appointment.getPatient().getId().equals(user.getId());
        boolean isDoctor = appointment.getDoctor().getId().equals(user.getId());

        if (!isPatient && !isDoctor) {
            throw new UnauthorizedException("No tienes permiso para cancelar esta cita");
        }
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BadRequestException("No se puede cancelar una cita completada");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse confirm(UserDetails userDetails, Long id) {
        return updateStatus(userDetails, id, AppointmentStatus.CONFIRMED);
    }

    @Transactional
    public AppointmentResponse reject(UserDetails userDetails, Long id) {
        return updateStatus(userDetails, id, AppointmentStatus.CANCELLED);
    }

    @Transactional
    public AppointmentResponse complete(UserDetails userDetails, Long id) {
        return updateStatus(userDetails, id, AppointmentStatus.COMPLETED);
    }

    public AppointmentResponse getById(Long id) {
        return AppointmentResponse.from(findById(id));
    }

    private AppointmentResponse updateStatus(UserDetails userDetails, Long id, AppointmentStatus newStatus) {
        Appointment appointment = findById(id);
        User doctor = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));

        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new UnauthorizedException("No tienes permiso para modificar esta cita");
        }

        appointment.setStatus(newStatus);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    private Appointment findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada"));
    }

    private PageResponse<AppointmentResponse> toPageResponse(Page<Appointment> page) {
        List<AppointmentResponse> content = page.getContent().stream()
                .map(AppointmentResponse::from)
                .collect(Collectors.toList());

        return PageResponse.<AppointmentResponse>builder()
                .data(content)
                .page(page.getNumber())
                .limit(page.getSize())
                .total(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
