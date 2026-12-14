package fr.julie.service;

import fr.julie.Application;
import fr.julie.ApplicationNotFoundException;
import fr.julie.Company;
import fr.julie.Status;
import fr.julie.dto.ApplicationResponse;
import fr.julie.dto.CreateApplicationRequest;
import fr.julie.dto.UpdateApplicationStatusRequest;
import fr.julie.repository.InMemoryApplicationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ApplicationService {

    private final InMemoryApplicationRepository repository;

    public ApplicationService(InMemoryApplicationRepository repository) {
        this.repository = repository;
    }

    public List<ApplicationResponse> getAllApplications() {
        Map<Long, Application> applications = repository.findAll();

        return applications.entrySet()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ApplicationResponse createApplication(CreateApplicationRequest request) {
        Company company = new Company(request.companyName(), request.city(), request.remote());
        Application application = new Application(company, request.position(), request.status(), request.daysSinceApplication());

        long id = repository.save(application);

        return this.toResponse(Map.entry(id, application));
    }

    public ApplicationResponse getApplicationById(long id) {
        Application application = repository.findById(id).orElseThrow(() -> new ApplicationNotFoundException("Aucune candidature trouvée pour l'id " + id));

        return this.toResponse(Map.entry(id, application));
    }

    public ApplicationResponse updateApplicationStatus(long id, UpdateApplicationStatusRequest request) {
        Application application = repository.findById(id).orElseThrow(() -> new ApplicationNotFoundException("Aucune candidature trouvée pour l'id " + id));
        application.setStatus(request.status());
        return this.toResponse(Map.entry(id, application));
    }

    public void deleteApplication(long id) {
        boolean removed = repository.deleteById(id);
        if (!removed) {
            throw new ApplicationNotFoundException("Aucune candidature trouvée pour l'id " + id);
        }
    }

    private ApplicationResponse toResponse(Map.Entry<Long, Application> entry) {
        Application application = entry.getValue();
        Company company = application.getCompany();

        return new ApplicationResponse(entry.getKey(), company.name(), company.city(), company.remote(), application.getPosition(), application.getStatus(), application.getDaysSinceApplication(), application.followUpMessage());
    }
}
