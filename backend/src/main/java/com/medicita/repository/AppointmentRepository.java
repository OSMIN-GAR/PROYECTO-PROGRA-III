package com.medicita.repository;

import com.medicita.entity.Appointment;
import com.medicita.entity.User;
import com.medicita.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    Page<Appointment> findByPatient(User patient, Pageable pageable);

    Page<Appointment> findByPatientAndStatus(User patient, AppointmentStatus status, Pageable pageable);

    Page<Appointment> findByDoctor(User doctor, Pageable pageable);

    Page<Appointment> findByDoctorAndStatus(User doctor, AppointmentStatus status, Pageable pageable);

    Page<Appointment> findByDoctorAndDate(User doctor, LocalDate date, Pageable pageable);

    Page<Appointment> findByDoctorAndDateAndStatus(User doctor, LocalDate date, AppointmentStatus status, Pageable pageable);

    List<Appointment> findByDoctorAndDate(User doctor, LocalDate date);

    long countByDoctor(User doctor);

    long countByDoctorAndStatus(User doctor, AppointmentStatus status);

    long countByDoctorAndDate(User doctor, LocalDate date);

    @Query("SELECT COUNT(DISTINCT a.patient) FROM Appointment a WHERE a.doctor = :doctor")
    long countDistinctPatientsByDoctor(@Param("doctor") User doctor);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.doctor = :doctor AND a.status = 'COMPLETED' AND " +
           "MONTH(a.date) = MONTH(CURRENT_DATE) AND YEAR(a.date) = YEAR(CURRENT_DATE)")
    long countCompletedThisMonth(@Param("doctor") User doctor);

    long countByStatus(AppointmentStatus status);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.date = CURRENT_DATE")
    long countTodayAppointments();

    @Query("SELECT COALESCE(SUM(a.consultationFee), 0) FROM Appointment a WHERE a.status = 'COMPLETED' AND " +
           "MONTH(a.date) = MONTH(CURRENT_DATE) AND YEAR(a.date) = YEAR(CURRENT_DATE)")
    java.math.BigDecimal sumRevenueThisMonth();
}
