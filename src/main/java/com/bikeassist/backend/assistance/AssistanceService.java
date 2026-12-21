package com.bikeassist.backend.assistance;

import com.bikeassist.backend.common.*;
import com.bikeassist.backend.mechanic.Mechanic;
import com.bikeassist.backend.mechanic.MechanicRepository;
import java.util.*;

import org.springframework.stereotype.Service;

@Service
public class AssistanceService {
    
    private final MechanicRepository mechanicRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final SymptomAnalyzer symptomAnalyzer;
    
    public AssistanceService(MechanicRepository mechanicRepository, ServiceRequestRepository serviceRequestRepository, SymptomAnalyzer symptomAnalyzer){
        this.mechanicRepository = mechanicRepository;
        this.serviceRequestRepository = serviceRequestRepository;
        this.symptomAnalyzer = symptomAnalyzer;
    }

    public ServiceRequest createRequest(ServiceRequest request){
        IssueSeverity severity = symptomAnalyzer.analyzeSeverity(request.getIssueDescription());
        request.setIssueSeverity(severity);
        
        if(severity == IssueSeverity.MAJOR){
            request.setServiceMode(ServiceMode.TOWING);
            request.setStatus("TOWING_REQUIRED");
            request.setExtraCharge(500.0);
        } else {
            request.setServiceMode(ServiceMode.ON_SITE);
            request.setStatus("PENDING");
            request.setExtraCharge(0.0);
        }
        return serviceRequestRepository.save(request);
    }
    
    public List<Mechanic> findNearByMechanics(double riderLat, double riderLong, IssueCategory issueCategory, List<Long> rejectedMechanicIds){
        double[] radiusTiers = {5.0, 15.0, 30.0};

        for(double radius : radiusTiers){
            List<Mechanic> matches = searchWithinRadius(riderLat, riderLong, issueCategory, radius, rejectedMechanicIds);
            if(!matches.isEmpty()){
                return matches;
            }
        }
        return new ArrayList<>();
    }

    public List<Mechanic> searchWithinRadius(double riderLat, double riderLong, IssueCategory issueCategory, double radius, List<Long> rejectedMechanicIds){
        List<Mechanic> allMechanics = mechanicRepository.findAll();
        List<Mechanic> nearByMatches = new ArrayList<>();

        for(Mechanic m : allMechanics){
            if(!m.isAvailable()){
                continue;
            }
            if(rejectedMechanicIds != null && rejectedMechanicIds.contains(m.getId())){
                continue;
            }
            if(m.getSpeciality() != issueCategory && m.getSpeciality() != IssueCategory.ALL){
                continue;
            }
            double distance = calculateDistance(riderLat, riderLong, m.getLatitude(), m.getLongitude());
            if(distance <= radius){
                nearByMatches.add(m);
            }
        }
        nearByMatches.sort((m1, m2) ->{
            double d1 = calculateDistance(riderLat, riderLong, m1.getLatitude(), m1.getLongitude());
            double d2 = calculateDistance(riderLat, riderLong, m2.getLatitude(), m2.getLongitude());
            return Double.compare(d1, d2);
        });
        return nearByMatches;
    }

    private double calculateDistance(double riderLat, double riderLong, double userLat, double userLong){
        final double EARTH_RADIUS_KM = 6371.0;
        double dLat = Math.toRadians(userLat - riderLat);
        double dLong = Math.toRadians(userLong - riderLong);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(Math.toRadians(riderLat)) * Math.cos(Math.toRadians(userLat)) * Math.sin(dLong / 2) * Math.sin(dLong / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    public ServiceRequest acceptRequest(Long requestId, Long mechanicId){
        Optional<ServiceRequest> optReq = serviceRequestRepository.findById(requestId);
        if(optReq.isEmpty()){
            throw new RuntimeException("Request not found");
        }
        ServiceRequest request = optReq.get();
        if(request.getRejectedMechanicIds().contains(mechanicId)){
            throw new RuntimeException("Mechanic has already rejected this request");
        }
        
        Optional<Mechanic> optMech = mechanicRepository.findById(mechanicId);
        if(optMech.isEmpty()){
            throw new RuntimeException("Mechanic not found");
        }
        Mechanic mechanic = optMech.get();
        if(!mechanic.isAvailable()){
            throw new RuntimeException("Mechanic is not available");
        }
        mechanic.setAvailable(false);
        mechanicRepository.save(mechanic);
        
        request.setStatus("ACCEPTED");
        request.setAssignedMechanicId(mechanicId);
        return serviceRequestRepository.save(request);
    }

    public List<Mechanic> rejectRequest(Long requestId, Long mechanicId){
        Optional<ServiceRequest> optReq = serviceRequestRepository.findById(requestId);
        if(optReq.isEmpty()){
            throw new RuntimeException("Request not found");
        }
        
        ServiceRequest request = optReq.get();
        if(!request.getRejectedMechanicIds().contains(mechanicId)){
            request.getRejectedMechanicIds().add(mechanicId);
        }
        List<Mechanic> nextMatches = findNearByMechanics(request.getLatitude(), request.getLongitude(), IssueCategory.ALL, request.getRejectedMechanicIds());
        if(nextMatches.isEmpty()){
            request.setStatus("NO_MECHANICS_AVAILABLE");
        }
        
        serviceRequestRepository.save(request);
        return nextMatches;
    }
    
    public ServiceRequest completeRequest(Long requestId){
        Optional<ServiceRequest> optReq = serviceRequestRepository.findById(requestId);
        if(optReq.isEmpty()){
            throw new RuntimeException("Request not found");
        }
        ServiceRequest request = optReq.get();
        if(!"ACCEPTED".equals(request.getStatus())){
            throw new RuntimeException("Request is not in ACCEPTED state");
        }
        if(request.getAssignedMechanicId() != null){
            Optional<Mechanic> optMech = mechanicRepository.findById(request.getAssignedMechanicId());
            if(optMech.isPresent()){
                Mechanic mechanic = optMech.get();
                mechanic.setAvailable(true);
                mechanicRepository.save(mechanic);
            }
        }
        request.setStatus("COMPLETED");
        return serviceRequestRepository.save(request);
    }

    public List<ServiceRequest> getAllRequests(){
        return serviceRequestRepository.findAll();
    }
}