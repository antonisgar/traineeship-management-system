package myy803.traineeshipmanagement.services;

import java.util.List;

import myy803.traineeshipmanagement.domain.Committee;
import myy803.traineeshipmanagement.domain.CompanyEvaluation;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;

public interface CommitteeService {

	Committee retrieveProfile(String username);
	void saveProfile(Committee committee);
	boolean usernameExists(String username);
	List<Student> retrieveApplicantStudents();
	List<TraineeshipPosition> retrieveAvailablePositions(String studentUsername, String strategy);
	List<TraineeshipPosition> retrieveInProgressApplications();
	List<TraineeshipPosition> retrieveRunningPositions();
	List<TraineeshipPosition> retrieveCompletedPositions();
	List<TraineeshipPosition> retrieveMatchingPositions(Student student);
	List<StudentEvaluation> retrieveStudentEvaluations(TraineeshipPosition position);
	List<CompanyEvaluation> retrieveCompanyEvaluations(TraineeshipPosition position);
	List<Professor> retrieveMatchingProfessors(int positionId, String strategy);
	TraineeshipPosition retrievePositionById(int id);
	Student retrieveStudentById(String username);
	Professor retrieveProfessorById(String username);
	void gradePosition(TraineeshipPosition position, boolean grade);
	void assignPosition(int positionId, String studentUsername);
	void assignSupervisor(int positionId, String supervisorUsername);
}