package myy803.traineeshipmanagement.services;

import java.util.List;

import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;

public interface CompanyService {

	Company retrieveProfile(String username);
	void saveProfile(Company company);
	boolean usernameExists(String username);
	void createNewPosition(TraineeshipPosition position);
	List<TraineeshipPosition> retrieveOfferedPositions(Company company);
	List<TraineeshipPosition> retrieveAssignedPositions(Company company);
	TraineeshipPosition retrievePositionById(int id);
	void deletePosition(TraineeshipPosition position);
	void evaluateStudent(TraineeshipPosition position, int motivation, int effectiveness, int efficiency);
	
}