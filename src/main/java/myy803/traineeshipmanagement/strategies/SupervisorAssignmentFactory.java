package myy803.traineeshipmanagement.strategies;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SupervisorAssignmentFactory {

	@Autowired
	private AssignmentBasedOnInterests assignmentBasedOnInterests;
	
	@Autowired
	private AssignmentBasedOnInterestsAndLoad assignmentBasedOnInterestsAndLoad;
	
	@Autowired
	private AssignmentWithoutStrategy assignmentWithoutStrategy;
	
	public SupervisorAssignmentStrategy create(String strategy) {
		if (strategy.equals("interests")) {
			return assignmentBasedOnInterests;
		}
		else if (strategy.equals("load")) {
			return assignmentBasedOnInterestsAndLoad;
		}
		else {
			return assignmentWithoutStrategy;
		}
	}
	
}