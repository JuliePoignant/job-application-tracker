package fr.julie.repository;

import fr.julie.Application;
import fr.julie.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ApplicationRepository extends JpaRepository<Application, Long> {
    Page<Application> findByStatus(Status status, Pageable pageable);
}
