package org.example.visits.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.visits.dto.*;
import org.example.visits.entity.Doctor;
import org.example.visits.entity.Patient;
import org.example.visits.entity.Visit;

import org.example.visits.repostitory.VisitRepository;
import org.example.visits.service.PatientService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final VisitRepository visitRepository;


    @Override
    public Optional<PatientsList> getPatients(int page, int size, String search, Optional<List<Long>> doctorsIds) {

        List<Visit> visits;
        if (search != null) {
            visits = visitRepository.findByPatientFirstName(search);
        } else {
            visits = null;
        }
        Patient patient = visits.get(0).getPatient();
        List<Long> doctorIds = visits.stream()
                .map(v -> v.getDoctor().getId())
                .distinct()
                .toList();
        List<DoctorPatientCount> counts = visitRepository.countPatientsByDoctors(doctorIds);

        Map<Long, Long> doctorPatientCountMap = counts.stream()
                .collect(Collectors.toMap(DoctorPatientCount::doctorId, DoctorPatientCount::count));

        List<VisitResponse> visitResponses = visits.stream()
                .map(v -> {
                    Doctor d = v.getDoctor();
                    int totalPatients = doctorPatientCountMap.getOrDefault(d.getId(), 0L).intValue();

                    DoctorStatistics doctorStats =
                            new DoctorStatistics(d.getFirstName(), d.getLastName(), totalPatients);

                    return new VisitResponse(
                            v.getStart().toString(),
                            v.getEnd().toString(),
                            doctorStats
                    );
                })
                .skip((long) page * size)
                .limit(size)
                .toList();

        PatientsAndVisits patientsAndVisits = new PatientsAndVisits(
                patient.getFirstName(),
                patient.getLastName(),
                visitResponses
        );

        PatientsList result = new PatientsList(List.of(patientsAndVisits), doctorPatientCountMap.size());
        return Optional.of(result);
    }

    public Optional<PatientsList> getPatientsByDoctors(int page, int size, List<Long> doctorIds) {
        if (doctorIds == null || doctorIds.isEmpty()) {
            return Optional.empty();
        }

        List<Visit> visits = visitRepository.findByDoctorIds(doctorIds);

        if (visits.isEmpty()) {
            return Optional.empty();
        }

        List<DoctorPatientCount> counts = visitRepository.countPatientsByDoctors(doctorIds);
        Map<Long, Long> doctorPatientCountMap = counts.stream()
                .collect(Collectors.toMap(DoctorPatientCount::doctorId, DoctorPatientCount::count));

        Map<Patient, List<Visit>> visitsByPatient = visits.stream()
                .collect(Collectors.groupingBy(Visit::getPatient));

        List<PatientsAndVisits> patientsAndVisitsList = visitsByPatient.entrySet().stream()
                .map(entry -> {
                    Patient patient = entry.getKey();
                    List<Visit> patientVisits = entry.getValue();

                    List<VisitResponse> visitResponses = patientVisits.stream()
                            .map(v -> {
                                Doctor d = v.getDoctor();
                                int totalPatients = doctorPatientCountMap.getOrDefault(d.getId(), 0L).intValue();

                                DoctorStatistics doctorStats = new DoctorStatistics(
                                        d.getFirstName(),
                                        d.getLastName(),
                                        totalPatients
                                );

                                return new VisitResponse(
                                        v.getStart().toString(),
                                        v.getEnd().toString(),
                                        doctorStats
                                );
                            })
                            .toList();

                    return new PatientsAndVisits(
                            patient.getFirstName(),
                            patient.getLastName(),
                            visitResponses
                    );
                })
                .skip((long) page * size)
                .limit(size)
                .toList();

        PatientsList result = new PatientsList(
                patientsAndVisitsList,
                visitsByPatient.size()
        );

        return Optional.of(result);
    }

    public Optional<PatientsList> getFilteredPatients(int page, int size, String search, Optional<List<Long>> doctorsIds) {
        List<Visit> visits;

        if (search != null && doctorsIds.isPresent() && !doctorsIds.get().isEmpty()) {
            visits = visitRepository.findByPatientFirstNameAndDoctorIds(search, doctorsIds.get());
        } else if (search != null) {
            visits = visitRepository.findByPatientFirstName(search);
        } else if (doctorsIds.isPresent() && !doctorsIds.get().isEmpty()) {
            visits = visitRepository.findByDoctorIds(doctorsIds.get());
        } else {
            return Optional.empty();
        }

        if (visits.isEmpty()) {
            return Optional.empty();
        }

        List<Long> doctorIds = visits.stream()
                .map(v -> v.getDoctor().getId())
                .distinct()
                .toList();

        List<DoctorPatientCount> counts = visitRepository.countPatientsByDoctors(doctorIds);
        Map<Long, Long> doctorPatientCountMap = counts.stream()
                .collect(Collectors.toMap(DoctorPatientCount::doctorId, DoctorPatientCount::count));

        Map<Patient, List<Visit>> visitsByPatient = visits.stream()
                .collect(Collectors.groupingBy(Visit::getPatient));

        List<PatientsAndVisits> patientsAndVisitsList = visitsByPatient.entrySet().stream()
                .map(entry -> {
                    Patient patient = entry.getKey();
                    List<Visit> patientVisits = entry.getValue();

                    List<VisitResponse> visitResponses = patientVisits.stream()
                            .map(v -> {
                                Doctor d = v.getDoctor();
                                int totalPatients = doctorPatientCountMap.getOrDefault(d.getId(), 0L).intValue();

                                DoctorStatistics doctorStats = new DoctorStatistics(
                                        d.getFirstName(),
                                        d.getLastName(),
                                        totalPatients
                                );

                                return new VisitResponse(
                                        v.getStart().toString(),
                                        v.getEnd().toString(),
                                        doctorStats
                                );
                            })
                            .toList();

                    return new PatientsAndVisits(
                            patient.getFirstName(),
                            patient.getLastName(),
                            visitResponses
                    );
                })
                .skip((long) page * size)
                .limit(size)
                .toList();


        PatientsList result = new PatientsList(patientsAndVisitsList,visitsByPatient.size());
        return Optional.of(result);
    }


}