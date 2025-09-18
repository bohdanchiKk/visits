package org.example.visits;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.example.visits.entity.Doctor;
import org.example.visits.entity.Patient;
import org.example.visits.entity.Visit;
import org.example.visits.repostitory.DoctorRepository;
import org.example.visits.repostitory.PatientRepository;
import org.example.visits.repostitory.VisitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Component
@AllArgsConstructor
public class TestDataLoader implements CommandLineRunner {
    private final PatientRepository patientRepo;
    private final DoctorRepository doctorRepo;
    private final VisitRepository visitRepo;
    private final Random random = new Random();


    @Override
    @Transactional
    public void run(String... args) {
        int doctorsCount = 200;
        int patientsCount = 10000;
        for (int i=0;i<doctorsCount;i++) {
            Doctor doc = new Doctor();
            doc.setFirstName("DocFN" + i);
            doc.setLastName("DocLN" + i);
            String[] zones = new String[]{"Europe/Kyiv","America/New_York","Europe/London","Asia/Tokyo"};
            doc.setTimezone(zones[i % zones.length]);
            doctorRepo.save(doc);
        }
        List<Doctor> doctors = doctorRepo.findAll();

        for (int i=0;i<patientsCount;i++) {
            Patient p = new Patient();
            p.setFirstName("PatFN" + i);
            p.setLastName("PatLN" + i);
            patientRepo.save(p);
        }
        List<Patient> patients = patientRepo.findAll();

        for (Patient p: patients) {
            int visitDoctors = 1 + random.nextInt(5);
            Collections.shuffle(doctors);
            for (int k=0;k<visitDoctors;k++) {
                Doctor d = doctors.get(k);
                int visitsCount = 1 + random.nextInt(5);
                for (int v=0; v<visitsCount; v++) {
                    long daysAgo = random.nextInt(365*2);
                    Instant start = Instant.now().minus(Duration.ofDays(daysAgo)).minus(Duration.ofHours(random.nextInt(24)));
                    Instant end = start.plus(Duration.ofMinutes(15 + random.nextInt(90)));
                    Visit visit = Visit.builder()
                            .patient(p)
                            .doctor(d)
                            .start(start)
                            .end(end)
                            .build();
                    visitRepo.save(visit);
                }
            }
        }
    }
}

