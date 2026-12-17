package fr.julie.repository;

import fr.julie.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByNameAndCityAndRemote(String name, String city, boolean remote);
}
