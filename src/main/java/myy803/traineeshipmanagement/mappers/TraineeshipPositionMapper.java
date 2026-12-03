package myy803.traineeshipmanagement.mappers;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;

public interface TraineeshipPositionMapper extends JpaRepository<TraineeshipPosition,String>{

	Optional<TraineeshipPosition> findById(int id);
	Optional<TraineeshipPosition> findByStudent(Student student);
	Optional<TraineeshipPosition> findByTitle(String title);
	List<TraineeshipPosition> findByCompanyAndIsAssigned(Company company,boolean isAssigned);
	List<TraineeshipPosition> findBySupervisor(Professor professor);
	List<TraineeshipPosition> findByIsAssigned(boolean isAssigned);
	List<TraineeshipPosition> findByIsCompleted(boolean isCompleted);
	
}