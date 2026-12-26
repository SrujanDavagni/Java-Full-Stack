package com.bikeassist.backend.mechanic;

import com.bikeassist.backend.common.IssueCategory;
import jakarta.persistence.*;

@Entity
public class Mechanic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Version
    private Long version;
    
    private String name;
    private String phoneNumber;
    private double latitude;
    private double longitude;
    
    @Enumerated(EnumType.STRING)
    private IssueCategory speciality;
    private boolean available = true;

    public Mechanic() {
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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

    public IssueCategory getSpeciality() {
        return speciality;
    }
    public void setSpeciality(IssueCategory speciality) {
        this.speciality = speciality;
    }

    public boolean isAvailable() {
        return available;
    }
    public void setAvailable(boolean available) {
        this.available = available;
    }
    
    public Long getVersion() {
        return version;
    }
    public void setVersion(Long version) {
        this.version = version;
    }
}
