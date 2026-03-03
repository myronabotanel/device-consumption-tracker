package com.example.demo.controllers;

import com.example.demo.entities.HourlyEnergyConsumption;
import com.example.demo.services.MonitoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/")
public class MonitoringController {

	@Autowired
	private MonitoringService monitoringService;


	@GetMapping("/devices/{deviceId}/consumption")
	public ResponseEntity<List<HourlyEnergyConsumption>> getDeviceConsumption(
			@PathVariable("deviceId") UUID deviceId,
			@RequestParam(value = "date", required = false)
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
	) {
		LocalDate queryDate = (date != null) ? date : LocalDate.now();
		List<HourlyEnergyConsumption> result = monitoringService.getConsumptionForDay(deviceId, queryDate);
		return ResponseEntity.ok(result);
	}

}
