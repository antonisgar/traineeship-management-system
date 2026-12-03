package myy803.traineeshipmanagement.mappers;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import myy803.traineeshipmanagement.domain.Student;

public interface StudentMapper extends JpaRepository<Student,String>{
	
	Optional<Student> findByUsername(String username);
	List<Student> findByLookingForTraineeship(boolean lookingForTraineeship);
	
}