package com.amrita.eval.vaccinetracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.amrita.eval.vaccinetracker.entity.VaccineRecord;

@Repository
public interface VaccineRepository extends JpaRepository<VaccineRecord, Long> {
	// Standard CRUD methods are already included here!
}