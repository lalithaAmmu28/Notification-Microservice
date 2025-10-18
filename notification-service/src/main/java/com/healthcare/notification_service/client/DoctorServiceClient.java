package com.healthcare.notification_service.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.healthcare.notification_service.dto.DoctorDto;


@FeignClient(name = "doctor-service")
public interface DoctorServiceClient {
    @GetMapping("/api/doctors/{id}")
    DoctorDto getDoctor(@PathVariable("id") Long id);
}
