package com.bikeassist.backend.model;

import jakarta.persistence.*;

@Entity
public class ServiceRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    
    private String riderName;
    private String riderPhone;
    private double latitude;
    private double longitude;

    @Enumerated(EnumType.STRING)
    private IssueCategory issueCategory;

    private String status = "PENDING";
    private Long assignedMechanicId;

    public ServiceRequest(){

    }

    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }

    public String getRiderName() {
        return riderName;
    }
    public void setRiderName(String riderName) {
        this.riderName = riderName;
    }

    public String getRiderPhone() {
        return riderPhone;
    }
    public void setRiderPhone(String riderPhone) {
        this.riderPhone = riderPhone;
    }

    public double getLatitude() {
        return latitude;
    }
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public IssueCategory getIssueCategory() {
        return issueCategory;
    }
    public void setIssueCategory(IssueCategory issueCategory) {
        this.issueCategory = issueCategory;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    public Long getAssignedMechanicId() {
        return assignedMechanicId;
    }
    public void setAssignedMechanicId(Long assignedMechanicId) {
        this.assignedMechanicId = assignedMechanicId;
    }
}