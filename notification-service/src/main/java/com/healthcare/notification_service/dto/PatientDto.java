package com.healthcare.notification_service.dto;

public class PatientDto {
    private Long id;
    private String fullname;
    private String email;

    public PatientDto() {}

    public PatientDto(Long id, String fullname, String email) {
        this.id = id;
        this.fullname = fullname;
        this.email = email;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullname() { return fullname; }
    public void setFullname(String fullname) { this.fullname = fullname; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getName() {
        return fullname;
    }
}
