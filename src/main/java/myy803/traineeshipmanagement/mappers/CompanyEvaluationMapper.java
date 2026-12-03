package myy803.traineeshipmanagement.mappers;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import myy803.traineeshipmanagement.domain.CompanyEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;

public interface CompanyEvaluationMapper extends JpaRepository<CompanyEvaluation,String> {

	Optional<CompanyEvaluation> findById(int id);
	List<CompanyEvaluation> findByTraineeshipPosition(TraineeshipPosition traineeshipPosition);
	
}
