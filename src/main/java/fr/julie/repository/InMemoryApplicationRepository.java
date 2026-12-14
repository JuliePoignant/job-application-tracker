package fr.julie.repository;

import fr.julie.Application;
import fr.julie.Company;
import fr.julie.Status;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryApplicationRepository {
    private final Map<Long, Application> applicationsById = new LinkedHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public InMemoryApplicationRepository() {
        Company company = new Company("Google", "Nantes", false);
        Application application1 = new Application(company, "Développeur fullstack", Status.SENT, 3);
        Application application2 = new Application(company, "Junior frontend developer", Status.INTERVIEW, 20);
        Application application3 = new Application(company, "Développeur Java-React", Status.SENT, 20);

        save(application1);
        save(application2);
        save(application3);
    }

    public long save(Application application) {
        long id = nextId.getAndIncrement();
        applicationsById.put(id, application);
        return id;
    }

    public Map<Long, Application> findAll() {
        return new LinkedHashMap<>(applicationsById);
    }

    public Optional<Application> findById(long id) {
        return Optional.ofNullable(applicationsById.get(id));
    }

    public boolean deleteById(long id) {
        Application removed = applicationsById.remove(id);

        return removed != null;
    }
}
