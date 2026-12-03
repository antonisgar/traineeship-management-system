package myy803.traineeshipmanagement.services;

import java.util.List;

import myy803.traineeshipmanagement.domain.LogbookReport;
import myy803.traineeshipmanagement.domain.Student;

public interface StudentService {

	Student retrieveProfile(String username);
	void saveProfile(Student student);
	List<LogbookReport> retrieveLogbookReports();
	void addNewLogbookReport(LogbookReport report);
	boolean usernameExists(String username);
	
}