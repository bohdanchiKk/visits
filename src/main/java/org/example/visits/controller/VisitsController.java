package org.example.visits.controller;

import lombok.RequiredArgsConstructor;
import org.example.visits.dto.VisitRequest;
import org.example.visits.service.VisitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequiredArgsConstructor
public class VisitsController {
    private final VisitService visitService;

    @PostMapping("/post")
    public ResponseEntity<Void> createVisit(@RequestBody VisitRequest request){
        visitService.createVisit(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }



}
