package org.example.visits.dto;

import java.util.List;

public record PatientsList(List<PatientsAndVisits> visits, long count) {
}
