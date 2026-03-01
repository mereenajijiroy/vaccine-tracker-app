package com.amrita.eval.vaccinetracker.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.amrita.eval.vaccinetracker.entity.VaccineRecord;
import com.amrita.eval.vaccinetracker.repository.VaccineRepository;

@Service
public class VaccineService {

	@Autowired
	private VaccineRepository repository;

	public VaccineRecord saveRecord(VaccineRecord record) {
		// Logic: If it's Dose 1, set Dose 2 for 4 weeks later
		// This is a simple version of the "intelligent" requirement
		if (record.getNextDueDate() == null) {
			record.setNextDueDate(record.getAdministeredDate().plusWeeks(4));
		}
		return repository.save(record);
	}

	// 1. Logic to Update a record
	public VaccineRecord updateRecord(Long id, VaccineRecord newDetails) {
		return repository.findById(id).map(record -> {
			record.setPatientName(newDetails.getPatientName());
			record.setVaccineName(newDetails.getVaccineName());
			record.setAdministeredDate(newDetails.getAdministeredDate());

			// Recalculate the due date based on the new administered date
			record.setNextDueDate(newDetails.getAdministeredDate().plusDays(30));

			return repository.save(record);
		}).orElseThrow(() -> new RuntimeException("Record not found"));
	}

	// 2. Logic to Delete a record
	public void deleteRecord(Long id) {
		repository.deleteById(id);
	}

	public List<VaccineRecord> getAllRecords() {
		return repository.findAll();
	}
}