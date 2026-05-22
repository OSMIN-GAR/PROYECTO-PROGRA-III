package com.medicita.repository;

import com.medicita.entity.DoctorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {

    Optional<DoctorProfile> findByLicenseNumber(String licenseNumber);

    boolean existsByLicenseNumber(String licenseNumber);

    @Query("SELECT dp FROM DoctorProfile dp JOIN dp.user u WHERE " +
           "(:specialty IS NULL OR dp.specialty = :specialty) AND " +
           "(:name IS NULL OR LOWER(u.firstName) LIKE LOWER(CONCAT('%',:name,'%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%',:name,'%'))) AND " +
           "u.active = true AND dp.approved = true")
    Page<DoctorProfile> findByFilters(@Param("specialty") String specialty,
                                       @Param("name") String name,
                                       Pageable pageable);

    @Query("SELECT dp FROM DoctorProfile dp WHERE dp.specialty = :specialty AND dp.user.active = true")
    Page<DoctorProfile> findBySpecialty(@Param("specialty") String specialty, Pageable pageable);
}
