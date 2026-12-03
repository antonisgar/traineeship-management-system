package myy803.traineeshipmanagement.mappers;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;

public interface StudentEvaluationMapper extends JpaRepository<StudentEvaluation,String> {

	Optional<StudentEvaluation> findById(int id);
	List<StudentEvaluation> findByTraineeshipPosition(TraineeshipPosition traineeshipPosition);
	
}