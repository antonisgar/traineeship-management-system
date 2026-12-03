package myy803.traineeshipmanagement.mappers;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import myy803.traineeshipmanagement.domain.Professor;

public interface ProfessorMapper extends JpaRepository<Professor,String>{

	Optional<Professor> findByUsername(String username);
	
}