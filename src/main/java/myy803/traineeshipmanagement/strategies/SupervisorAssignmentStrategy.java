package myy803.traineeshipmanagement.strategies;

import java.util.List;

import myy803.traineeshipmanagement.domain.Professor;

public interface SupervisorAssignmentStrategy {

	List<Professor> assign(int positionId);
	
}