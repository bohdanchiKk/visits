package org.example.visits.dto;

public record VisitRequest(String start,
                           String end,
                           Long patientId,
                           Long doctorId) {
}
