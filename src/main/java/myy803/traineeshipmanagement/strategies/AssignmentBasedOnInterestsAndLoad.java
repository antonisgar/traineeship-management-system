package myy803.traineeshipmanagement.strategies;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.mappers.ProfessorMapper;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;

@Component
public class AssignmentBasedOnInterestsAndLoad implements SupervisorAssignmentStrategy {

	@Autowired
	private TraineeshipPositionMapper traineeshipPositionMapper;
	
	@Autowired
	private ProfessorMapper professorMapper;
	
	public List<Professor> assign(int positionId) {
		List<Professor> supervisors = new ArrayList<>();
		List<Professor> allSupervisors = professorMapper.findAll();
		TraineeshipPosition position = traineeshipPositionMapper.findById(positionId).get();
		String topics = position.getTopics();
		for (Professor supervisor:allSupervisors) {
			if (supervisor.getProfessorInterests().equals(topics)) {
				if (supervisor.getSupervisedPositions().size() == 0)
				supervisors.add(supervisor);
			}
		}
		return supervisors;
	}
	
}