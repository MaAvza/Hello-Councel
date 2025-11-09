package com.lawoffice.legalconsultationplatform.repositories;

import com.lawoffice.legalconsultationplatform.entities.LawyerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LawyerProfileRepository extends JpaRepository<LawyerProfile, Long> {

    boolean existsByLicenseNumber(String licenseNumber);

}