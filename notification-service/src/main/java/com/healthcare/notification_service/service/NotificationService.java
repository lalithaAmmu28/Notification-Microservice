package com.healthcare.notification_service.service;

import com.healthcare.notification_service.model.Notification;
import com.healthcare.notification_service.repository.NotificationRepository;
import com.healthcare.notification_service.dto.DoctorAssignedEvent;
import com.healthcare.notification_service.client.PatientServiceClient;
import com.healthcare.notification_service.client.DoctorServiceClient;
import com.healthcare.notification_service.dto.PatientDto;
import com.healthcare.notification_service.dto.DoctorDto;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NotificationService {

    private final JavaMailSender mailSender;
    private final NotificationRepository repo;
    private final RabbitTemplate rabbitTemplate;
    private final PatientServiceClient patientClient;
    private final DoctorServiceClient doctorClient;

    public NotificationService(JavaMailSender mailSender, NotificationRepository repo, RabbitTemplate rabbitTemplate,
                               PatientServiceClient patientClient, DoctorServiceClient doctorClient) {
        this.mailSender = mailSender;
        this.repo = repo;
        this.rabbitTemplate = rabbitTemplate;
        this.patientClient = patientClient;
        this.doctorClient = doctorClient;
    }

    public Notification createAndSend(String toEmail, String toName, String subject, String body, String eventType) {
        Notification entity = new Notification.Builder()
                .recipientEmail(toEmail)
                .recipientName(toName)
                .subject(subject)
                .body(body)
                .eventType(eventType)
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        repo.save(entity);

        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(toEmail);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);

            entity.setStatus("SENT");
            entity.setSentAt(LocalDateTime.now());
        } catch (Exception e) {
            entity.setStatus("FAILED");
            e.printStackTrace();
        }

        repo.save(entity);
        return entity;
    }

    public void publishDoctorAssignedEvent(DoctorAssignedEvent event) {
        // Fetch real patient/doctor info using Feign before sending
        PatientDto patient = patientClient.getPatient(event.getPatientId());
        DoctorDto doctor = doctorClient.getDoctor(event.getDoctorId());

        event.setPatientEmail(patient.getEmail());
        event.setPatientName(patient.getName());
        event.setDoctorEmail(doctor.getEmail());
        event.setDoctorName(doctor.getName());

        rabbitTemplate.convertAndSend(
                "healthcare.exchange",
                "doctor.assigned",
                event
        );
    }
}
