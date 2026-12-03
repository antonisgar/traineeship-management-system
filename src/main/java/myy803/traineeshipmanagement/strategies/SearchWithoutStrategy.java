package myy803.traineeshipmanagement.strategies;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;

@Component
public class SearchWithoutStrategy implements PositionsSearchStrategy {

	@Autowired
	private TraineeshipPositionMapper traineeshipPositionMapper;
	
	public List<TraineeshipPosition> search(String username) {
		List<TraineeshipPosition> allPositions = traineeshipPositionMapper.findByIsAssigned(false);
		return allPositions;
	}
	
}