package com.bikeassist.backend.assistance;

import com.bikeassist.backend.common.IssueSeverity;
import com.bikeassist.backend.common.ServiceMode;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
@Entity
public class ServiceRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    
    @ElementCollection
    private List<Long> rejectedMechanicIds = new ArrayList<>();
    
    private String riderName;
    private String riderPhone;
    private double latitude;
    private double longitude;

    private String issueDescription;
    @Enumerated(EnumType.STRING)
    private IssueSeverity issueSeverity;

    @Enumerated(EnumType.STRING)
    private ServiceMode serviceMode;
    private double extraCharge;
    
    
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

    public IssueSeverity getIssueSeverity() {
        return issueSeverity;
    }
    public void setIssueSeverity(IssueSeverity issueSeverity) {
        this.issueSeverity = issueSeverity;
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
    
    public List<Long> getRejectedMechanicIds() {
        return rejectedMechanicIds;
    }
    public void setRejectedMechanicIds(List<Long> rejectedMechanicIds) {
        this.rejectedMechanicIds = rejectedMechanicIds;
    }
    
    public String getIssueDescription() {
        return issueDescription;
    }
    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }
    
    public ServiceMode getServiceMode() {
        return serviceMode;
    }
    public void setServiceMode(ServiceMode serviceMode) {
        this.serviceMode = serviceMode;
    }
    
    public double getExtraCharge() {
        return extraCharge;
    }
    public void setExtraCharge(double extraCharge) {
        this.extraCharge = extraCharge;
    }
}