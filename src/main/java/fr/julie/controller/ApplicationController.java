package fr.julie.controller;

import fr.julie.Status;
import fr.julie.dto.ApplicationResponse;
import fr.julie.dto.CreateApplicationRequest;
import fr.julie.dto.UpdateApplicationStatusRequest;
import fr.julie.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Applications", description = "Job  application tracking")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @Operation(summary = "List all job applications")
    @GetMapping
    public Page<ApplicationResponse> getAllApplications(
            @RequestParam(required = false) Status status,
            @ParameterObject
            @PageableDefault(size = 10, sort = "daysSinceApplication", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.getAllApplications(status, pageable);
    }

    @Operation(summary = "Return one job application")
    @GetMapping("/{id}")
    public ApplicationResponse getApplicationById(
            @PathVariable long id) {
        return service.getApplicationById(id);
    }

    @Operation(summary = "Add a new job application")
    @PostMapping
    public ResponseEntity<ApplicationResponse> createApplication(
            @Valid
            @RequestBody
            CreateApplicationRequest request) {
        ApplicationResponse createdApplication = service.createApplication(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdApplication);
    }

    @Operation(summary = "Update a job application status")
    @PatchMapping("/{id}/status")
    public ApplicationResponse updateApplicationStatus(
            @PathVariable long id,
            @Valid
            @RequestBody
            UpdateApplicationStatusRequest request) {
        return service.updateApplicationStatus(id, request);
    }

    @Operation(summary = "Delete a job application")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApplication(
            @PathVariable long id) {
        service.deleteApplication(id);
        return ResponseEntity.noContent()
                .build();
    }
}
