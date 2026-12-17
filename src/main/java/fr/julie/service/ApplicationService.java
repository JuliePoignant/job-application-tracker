package fr.julie.service;

import fr.julie.Application;
import fr.julie.ApplicationNotFoundException;
import fr.julie.Company;
import fr.julie.Status;
import fr.julie.dto.ApplicationResponse;
import fr.julie.dto.CreateApplicationRequest;
import fr.julie.dto.UpdateApplicationStatusRequest;
import fr.julie.repository.ApplicationRepository;
import fr.julie.repository.CompanyRepository;
import jakarta.annotation.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;

    public ApplicationService(ApplicationRepository applicationRepository, CompanyRepository companyRepository) {
        this.applicationRepository = applicationRepository;
        this.companyRepository = companyRepository;
    }

    public Page<ApplicationResponse> getAllApplications(@Nullable Status status, Pageable pageable) {
        Page<Application> applications = status == null ? applicationRepository.findAll(pageable) : applicationRepository.findByStatus(status, pageable);

        return applications
                .map(this::toResponse);
    }

    public ApplicationResponse createApplication(CreateApplicationRequest request) {

        Company company = companyRepository.findByNameAndCityAndRemote(
                        request.companyName(),
                        request.city(),
                        request.remote()
                )
                .orElseGet(() -> {
                    Company newCompany = new Company(request.companyName(), request.city(), request.remote());
                    return companyRepository.save(newCompany);
                });
        Application application = new Application(
                company,
                request.position(),
                request.status(),
                request.daysSinceApplication()
        );

        Application savedApplication = applicationRepository.save(application);

        return this.toResponse(savedApplication);
    }

    public ApplicationResponse getApplicationById(long id) {
        Application application = findApplicationOrThrow(id);

        return this.toResponse(application);
    }

    public ApplicationResponse updateApplicationStatus(long id, UpdateApplicationStatusRequest request) {
        Application application = findApplicationOrThrow(id);
        application.setStatus(request.status());
        Application updatedApplication = applicationRepository.save(application);
        return this.toResponse(updatedApplication);
    }

    public void deleteApplication(long id) {
        Application application = findApplicationOrThrow(id);
        applicationRepository.delete(application);
    }

    private ApplicationResponse toResponse(Application application) {
        Company company = application.getCompany();

        return new ApplicationResponse(
                application.getId(),
                company.name(),
                company.city(),
                company.remote(),
                application.getPosition(),
                application.getStatus(),
                application.getDaysSinceApplication(),
                application.followUpMessage()
        );
    }

    private Application findApplicationOrThrow(long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Aucune candidature trouvée pour l'id " + id));
    }
}
