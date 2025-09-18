package org.example.visits.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.visits.dto.VisitRequest;
import org.example.visits.entity.Doctor;
import org.example.visits.entity.Patient;
import org.example.visits.entity.Visit;
import org.example.visits.repostitory.DoctorRepository;
import org.example.visits.repostitory.PatientRepository;
import org.example.visits.repostitory.VisitRepository;
import org.example.visits.service.VisitService;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZonedDateTime;

@Service
@RequiredArgsConstructor
public class VisitServiceImpl implements VisitService {
    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    @Override
    public void createVisit(VisitRequest visitRequest) {
        Doctor doctor = doctorRepository.findById(visitRequest.doctorId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found"));
        Patient patient = patientRepository.findById(visitRequest.patientId())
                .orElseThrow(() -> new EntityNotFoundException("Patient not found"));

        ZoneId doctorZone = ZoneId.of(doctor.getTimezone());
        ZonedDateTime start = ZonedDateTime.parse(visitRequest.start()).withZoneSameInstant(doctorZone);
        ZonedDateTime end = ZonedDateTime.parse(visitRequest.end()).withZoneSameInstant(doctorZone);

        boolean conflict = visitRepository.existsByDoctorAndTimeRange(doctor.getId(), start.toInstant(), end.toInstant());
        if (conflict) {
            throw new IllegalArgumentException("Doctor already has a visit at this time");
        }

        Visit visit = Visit.builder()
                .doctor(doctor)
                .patient(patient)
                .start(start.toInstant())
                .end(end.toInstant())
                .build();

        visitRepository.save(visit);

    }
}
