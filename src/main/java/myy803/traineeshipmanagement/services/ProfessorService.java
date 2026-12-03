package myy803.traineeshipmanagement.services;

import java.util.List;

import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;

public interface ProfessorService {

	Professor retrieveProfile(String username);
	void saveProfile(Professor professor);
	boolean usernameExists(String username);
	List<TraineeshipPosition> retrieveSupervisedPositions(Professor professor);
	void evaluateStudent(TraineeshipPosition position, int motivation, int effectiveness, int efficiency);
	void evaluateCompany(TraineeshipPosition position, int facilities, int guidance);
	TraineeshipPosition retrievePositionById(int id);
	
}