package org.example.visits.controller;

import lombok.RequiredArgsConstructor;
import org.example.visits.dto.PatientsList;
import org.example.visits.service.PatientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class PatientController {
    private final PatientService patientService;

    @GetMapping("/patients")
    public Optional<PatientsList> getPatients(
            @RequestParam(required = false) Optional<Integer> page,
            @RequestParam(required = false) Optional<Integer> size,
            @RequestParam (required = false)String search,
            @RequestParam(required = false) Optional<String> doctorIds
    ){
        var openPage = Math.max(1, page.orElse(1));
        var limitSize = Math.max(size.orElse(20), 1);
        List<Long> doctors = doctorIds.map(s -> Arrays.stream(s.split(","))
                        .map(String::trim)
                        .filter(t->!t.isEmpty())
                        .map(Long::valueOf)
                        .toList())
                .orElse(List.of());

        if (search == null){
            return patientService.getPatientsByDoctors(openPage,limitSize,doctors);
        }else if (doctorIds.isEmpty()){
            return patientService.getPatients(openPage, limitSize, search, Optional.of(doctors));
        }else return patientService.getFilteredPatients(openPage, limitSize, search, Optional.of(doctors));
    }
}
