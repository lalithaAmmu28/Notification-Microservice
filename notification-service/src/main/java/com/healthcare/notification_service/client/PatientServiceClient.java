package com.healthcare.notification_service.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.healthcare.notification_service.dto.PatientDto;

@FeignClient(name = "patient-service")
public interface PatientServiceClient {
    @GetMapping("/api/patients/{id}")
    PatientDto getPatient(@PathVariable("id") Long id);
}
