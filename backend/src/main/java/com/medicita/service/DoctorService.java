package com.medicita.service;

import com.medicita.dto.response.DoctorResponse;
import com.medicita.dto.response.DoctorStatsResponse;
import com.medicita.dto.response.PageResponse;
import com.medicita.dto.response.ScheduleResponse;
import com.medicita.entity.Appointment;
import com.medicita.entity.DoctorProfile;
import com.medicita.entity.User;
import com.medicita.enums.AppointmentStatus;
import com.medicita.exception.BadRequestException;
import com.medicita.exception.ResourceNotFoundException;
import com.medicita.repository.AppointmentRepository;
import com.medicita.repository.DoctorProfileRepository;
import com.medicita.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;

    public PageResponse<DoctorResponse> getDoctors(String specialty, String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<DoctorProfile> profilePage = doctorProfileRepository.findByFilters(
                (specialty != null && specialty.isBlank()) ? null : specialty,
                (name != null && name.isBlank()) ? null : name,
                pageable
        );

        List<DoctorResponse> content = profilePage.getContent().stream()
                .map(p -> DoctorResponse.from(p.getUser(), p))
                .collect(Collectors.toList());

        return PageResponse.<DoctorResponse>builder()
                .data(content)
                .page(profilePage.getNumber())
                .limit(profilePage.getSize())
                .total(profilePage.getTotalElements())
                .totalPages(profilePage.getTotalPages())
                .build();
    }

    public DoctorResponse getDoctorById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));
        DoctorProfile profile = user.getDoctorProfile();
        if (profile == null) {
            throw new ResourceNotFoundException("Perfil de doctor no encontrado");
        }
        return DoctorResponse.from(user, profile);
    }

    public DoctorStatsResponse getStats(UserDetails userDetails) {
        User doctor = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));

        long totalPatients = appointmentRepository.countDistinctPatientsByDoctor(doctor);
        long totalAppointments = appointmentRepository.countByDoctor(doctor);
        long todayAppointments = appointmentRepository.countByDoctorAndDate(doctor, LocalDate.now());
        long pendingAppointments = appointmentRepository.countByDoctorAndStatus(doctor, AppointmentStatus.PENDING);
        long completedThisMonth = appointmentRepository.countCompletedThisMonth(doctor);
        double rating = doctor.getDoctorProfile() != null ? doctor.getDoctorProfile().getRating() : 0.0;

        return DoctorStatsResponse.builder()
                .totalPatients(totalPatients)
                .totalAppointments(totalAppointments)
                .todayAppointments(todayAppointments)
                .pendingAppointments(pendingAppointments)
                .completedThisMonth(completedThisMonth)
                .rating(rating)
                .build();
    }

    @Transactional
    public DoctorResponse updateAvailability(UserDetails userDetails,
                                              List<String> availableDays,
                                              String startTime,
                                              String endTime) {
        User doctor = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));

        DoctorProfile profile = doctor.getDoctorProfile();
        if (profile == null) {
            throw new BadRequestException("El usuario no tiene perfil de doctor");
        }

        if (availableDays != null) {
            profile.setAvailableDays(String.join(",", availableDays));
        }
        if (startTime != null) {
            profile.setStartTime(startTime);
        }
        if (endTime != null) {
            profile.setEndTime(endTime);
        }

        doctorProfileRepository.save(profile);
        return DoctorResponse.from(doctor, profile);
    }

    public ScheduleResponse getSchedule(Long doctorId, String dateStr) {
        User doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));

        DoctorProfile profile = doctor.getDoctorProfile();
        if (profile == null) {
            throw new ResourceNotFoundException("Perfil de doctor no encontrado");
        }

        LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : LocalDate.now();

        List<Appointment> existing = appointmentRepository.findByDoctorAndDate(doctor, date);
        Set<String> bookedTimes = existing.stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .map(Appointment::getTime)
                .collect(Collectors.toSet());

        List<ScheduleResponse.TimeSlot> slots = generateTimeSlots(profile, bookedTimes);

        return ScheduleResponse.builder()
                .doctorId(doctorId)
                .date(date.toString())
                .slots(slots)
                .build();
    }

    private List<ScheduleResponse.TimeSlot> generateTimeSlots(DoctorProfile profile, Set<String> bookedTimes) {
        List<ScheduleResponse.TimeSlot> slots = new ArrayList<>();

        String start = profile.getStartTime() != null ? profile.getStartTime() : "08:00";
        String end = profile.getEndTime() != null ? profile.getEndTime() : "18:00";

        LocalTime current = LocalTime.parse(start);
        LocalTime endTime = LocalTime.parse(end);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        while (current.isBefore(endTime)) {
            String timeStr = current.format(formatter);
            slots.add(ScheduleResponse.TimeSlot.builder()
                    .time(timeStr)
                    .available(!bookedTimes.contains(timeStr))
                    .build());
            current = current.plusMinutes(30);
        }

        return slots;
    }
}
