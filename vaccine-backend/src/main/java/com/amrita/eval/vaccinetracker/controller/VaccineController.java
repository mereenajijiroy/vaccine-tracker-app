package com.amrita.eval.vaccinetracker.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.amrita.eval.vaccinetracker.entity.VaccineRecord;
import com.amrita.eval.vaccinetracker.service.VaccineService;

@RestController
@RequestMapping("/api/vaccines")
@CrossOrigin(origins = "http://localhost:5173") // Crucial for Vue.js to connect!
public class VaccineController {

	@Autowired
	private VaccineService service;

	@GetMapping
	public List<VaccineRecord> getAll() {
		return service.getAllRecords();
	}

	@PostMapping
	public VaccineRecord create(@RequestBody VaccineRecord record) {
		return service.saveRecord(record);
	}

	@PutMapping("/{id}")
	public VaccineRecord updateRecord(@PathVariable Long id, @RequestBody VaccineRecord record) {
		return service.updateRecord(id, record);
	}

	@DeleteMapping("/{id}")
	public void deleteRecord(@PathVariable Long id) {
		service.deleteRecord(id);
	}
}
