package myy803.traineeshipmanagement.mappers;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import myy803.traineeshipmanagement.domain.Committee;

public interface CommitteeMapper extends JpaRepository<Committee,String> {

	Optional<Committee> findByUsername(String username);
	
}