package myy803.traineeshipmanagement.mappers;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import myy803.traineeshipmanagement.domain.LogbookReport;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;

public interface LogbookReportMapper extends JpaRepository<LogbookReport,Integer> {
	
	Optional<LogbookReport> findById(int id);
	List<LogbookReport> findByTraineeshipPosition(TraineeshipPosition traineeshipPosition);
	
}