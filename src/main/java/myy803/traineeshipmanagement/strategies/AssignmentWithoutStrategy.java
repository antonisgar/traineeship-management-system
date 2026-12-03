package myy803.traineeshipmanagement.strategies;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.mappers.ProfessorMapper;

@Component
public class AssignmentWithoutStrategy implements SupervisorAssignmentStrategy {
	
	@Autowired
	private ProfessorMapper professorMapper;
	
	public List<Professor> assign(int positionId) {
		List<Professor> allSupervisors = professorMapper.findAll();
		return allSupervisors;
	}
	
}
