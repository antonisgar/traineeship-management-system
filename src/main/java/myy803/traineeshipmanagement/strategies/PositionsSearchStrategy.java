package myy803.traineeshipmanagement.strategies;

import java.util.List;

import myy803.traineeshipmanagement.domain.TraineeshipPosition;

public interface PositionsSearchStrategy {

	List<TraineeshipPosition> search(String username);
	
}