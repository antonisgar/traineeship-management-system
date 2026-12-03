package myy803.traineeshipmanagement.services;

import java.util.List;

import myy803.traineeshipmanagement.domain.*;

public interface NotificationsService {

	List<Notification> getNotifications(User receiver);
	void sendNotificationsForPositionAssignment(int positionId);
	void sendNotificationsForSupervisorAssignment(int positionId);
	void sendNotificationsForPositionEnd(int positionId);
	void sendNotificationToCompanyForEvaluation(int positionId, int facilities, int guidance);
	void sendNotificationToStudentByProfessorForEvaluation(int positionId, int motivation, int effectiveness, int efficiency);
	void sendNotificationToStudentByCompanyForEvaluation(int positionId, int motivation, int effectiveness, int efficiency);
	
}