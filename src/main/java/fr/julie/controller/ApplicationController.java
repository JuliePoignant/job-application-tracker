package fr.julie.controller;

import fr.julie.dto.ApplicationResponse;
import fr.julie.dto.CreateApplicationRequest;
import fr.julie.dto.UpdateApplicationStatusRequest;
import fr.julie.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public List<ApplicationResponse> getAllApplications() {
        return service.getAllApplications();
    }

    @GetMapping("/{id}")
    public ApplicationResponse getApplicationById(@PathVariable long id) {
        return service.getApplicationById(id);
    }

    @PostMapping
    public ResponseEntity<ApplicationResponse> createApplication(@Valid @RequestBody CreateApplicationRequest request) {
        ApplicationResponse createdApplication = service.createApplication(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdApplication);
    }

    @PatchMapping("/{id}/status")
    public ApplicationResponse updateApplicationStatus(@PathVariable long id, @Valid @RequestBody UpdateApplicationStatusRequest request) {
        return service.updateApplicationStatus(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApplication(@PathVariable long id) {
        service.deleteApplication(id);
        return ResponseEntity.noContent().build();
    }
}
