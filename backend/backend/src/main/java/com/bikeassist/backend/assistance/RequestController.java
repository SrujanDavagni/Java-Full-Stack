package com.bikeassist.backend.assistance;

import com.bikeassist.backend.common.IssueCategory;
import com.bikeassist.backend.mechanic.Mechanic;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/requests")
public class RequestController {
    private final AssistanceService assistanceService;

    public RequestController(AssistanceService assistanceService){
        this.assistanceService = assistanceService;
    }
    
    @PostMapping
    public List<Mechanic> requestHelp(@RequestBody ServiceRequest request){
        assistanceService.createRequest(request);
        return assistanceService.findNearByMechanics(request.getLatitude(), request.getLongitude(), IssueCategory.ALL, request.getRejectedMechanicIds());
    }
    
    @PutMapping("/{requestId}/reject")
    public List<Mechanic> rejectRequest(@PathVariable Long requestId, @RequestParam Long mechanicId){
        return assistanceService.rejectRequest(requestId, mechanicId);
    }

    @PutMapping("/{requestId}/accept")
    public ServiceRequest acceptRequest(@PathVariable Long requestId, @RequestParam Long mechanicId){
        return assistanceService.acceptRequest(requestId, mechanicId);
    }

    @PutMapping("/{requestId}/complete")
    public ServiceRequest completeRequest(@PathVariable Long requestId){
        return assistanceService.completeRequest(requestId);
    }

    @GetMapping("/rider/{riderPhone}")
    public List<ServiceRequest> getRequestsByRider(@PathVariable String riderPhone){
        return assistanceService.getRequestsByRiderPhone(riderPhone);
    }
    
    @PostMapping("/{id}/cancel")
    public ServiceRequest cancelRequest(@PathVariable Long id){
        return assistanceService.cancelRequest(id);
    }
    
    @GetMapping
    public List<ServiceRequest> getAllRequests(){
        return assistanceService.getAllRequests();
    }
}