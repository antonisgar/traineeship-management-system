package myy803.traineeshipmanagement.strategies;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.mappers.StudentMapper;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;

@Component
public class SearchBasedOnInterests implements PositionsSearchStrategy {

	@Autowired
	private TraineeshipPositionMapper traineeshipPositionMapper;
	
	@Autowired
	private StudentMapper studentMapper;
	
	public List<TraineeshipPosition> search(String username) {
		List<TraineeshipPosition> positions = new ArrayList<>();
		List<TraineeshipPosition> allPositions = traineeshipPositionMapper.findByIsAssigned(false);
		Student student = studentMapper.findById(username).get();
		String studentInterests = student.getStudentInterests();
		for (TraineeshipPosition position:allPositions) {
			if (position.getTopics().equals(studentInterests)) {
				positions.add(position);
			}
		}
		return positions;
	}
	
}