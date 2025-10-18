package com.healthcare.notification_service.listener;

import com.healthcare.notification_service.dto.DoctorAssignedEvent;
import com.healthcare.notification_service.service.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DoctorAssignedListener {

    private final NotificationService notificationService;

    public DoctorAssignedListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = "doctor.assigned.queue")
    public void onDoctorAssigned(DoctorAssignedEvent event) {
        // patient email
        String patientSubject = "Doctor Assigned to You";
        String patientBody = String.format(
                "Hello %s,\n\nDr. %s has been assigned to your case by %s.\n\nRegards,\nHealthcare Team",
                event.getPatientName(), event.getDoctorName(), event.getAssignedBy());

        notificationService.createAndSend(
                event.getPatientEmail(),
                event.getPatientName(),
                patientSubject,
                patientBody,
                "DOCTOR_ASSIGNED"
        );

        // doctor email
        String doctorSubject = "New Patient Assigned";
        String doctorBody = String.format(
                "Hello Dr. %s,\n\nYou have been assigned to patient %s (ID: %d) by %s.\n\nRegards,\nHealthcare Team",
                event.getDoctorName(), event.getPatientName(), event.getPatientId(), event.getAssignedBy());

        notificationService.createAndSend(
                event.getDoctorEmail(),
                event.getDoctorName(),
                doctorSubject,
                doctorBody,
                "DOCTOR_ASSIGNED"
        );
    }
}
