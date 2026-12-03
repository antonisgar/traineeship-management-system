package myy803.traineeshipmanagement.mappers;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import myy803.traineeshipmanagement.domain.Company;

public interface CompanyMapper extends JpaRepository<Company,String> {
	
	Optional<Company> findByUsername(String username);
	
}