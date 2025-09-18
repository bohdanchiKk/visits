package org.example.visits.service;


import org.example.visits.dto.PatientsList;

import java.util.List;
import java.util.Optional;

public interface PatientService {
    Optional<PatientsList> getPatients(int page,
                                       int size,
                                       String search,
                                       Optional<List<Long>> doctorsIds );

    Optional<PatientsList> getPatientsByDoctors(int page, int size, List<Long> doctorIds);
    Optional<PatientsList> getFilteredPatients(int page, int size, String search, Optional<List<Long>> doctorsIds);
}
