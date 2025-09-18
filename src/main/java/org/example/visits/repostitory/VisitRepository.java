package org.example.visits.repostitory;


import org.example.visits.dto.DoctorPatientCount;
import org.example.visits.entity.Visit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;


@Repository
public interface VisitRepository extends JpaRepository<Visit,Long> {
    @Query("""
        SELECT CASE WHEN COUNT(v) > 0 THEN true ELSE false END
        FROM Visit v
        WHERE v.doctor.id = :doctorId
          AND v.start < :endTime
          AND v.end > :startTime
    """)
    boolean existsByDoctorAndTimeRange(
            @Param("doctorId") Long doctorId,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime
    );



    List<Visit> findByPatientFirstName(@Param("firstName") String firstName);


    @Query("""
    SELECT new org.example.visits.dto.DoctorPatientCount(v.doctor.id, COUNT(DISTINCT v.patient.id))
    FROM Visit v
    WHERE v.doctor.id IN :doctorIds
    GROUP BY v.doctor.id
    """)
    List<DoctorPatientCount> countPatientsByDoctors(@Param("doctorIds") List<Long> doctorIds);

    @Query("""
    SELECT v 
    FROM Visit v
    JOIN FETCH v.patient p
    JOIN FETCH v.doctor d
    WHERE d.id IN :doctorIds
    """)
    List<Visit> findByDoctorIds(@Param("doctorIds") List<Long> doctorIds);

    @Query("""
    SELECT v
    FROM Visit v
    JOIN FETCH v.patient p
    JOIN FETCH v.doctor d
    WHERE p.firstName = :firstName
      AND d.id IN :doctorIds
    """)
    List<Visit> findByPatientFirstNameAndDoctorIds(@Param("firstName") String firstName,
                                                   @Param("doctorIds") List<Long> doctorIds);






}
