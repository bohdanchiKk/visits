package org.example.visits.dto;

public record VisitResponse(String start,
                            String end,
                            DoctorStatistics doctor) {
}
