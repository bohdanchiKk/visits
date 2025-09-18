package org.example.visits.dto;

import java.util.List;

public record PatientsAndVisits(String firstName,
                                String lastName,
                                List<VisitResponse> lastVisits) {
}
