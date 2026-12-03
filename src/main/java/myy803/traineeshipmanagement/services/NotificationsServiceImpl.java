package myy803.traineeshipmanagement.services;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import myy803.traineeshipmanagement.domain.Committee;
import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.Notification;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.domain.User;
import myy803.traineeshipmanagement.mappers.CommitteeMapper;
import myy803.traineeshipmanagement.mappers.CompanyMapper;
import myy803.traineeshipmanagement.mappers.NotificationMapper;
import myy803.traineeshipmanagement.mappers.ProfessorMapper;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;

@Service
public class NotificationsServiceImpl implements NotificationsService {

	@Autowired
	private NotificationMapper notificationMapper;
	
	@Autowired
	private ProfessorMapper professorMapper;
	
	@Autowired
	private CompanyMapper companyMapper;
	
	@Autowired
	private CommitteeMapper committeeMapper;
	
	@Autowired
	private TraineeshipPositionMapper traineeshipPositionMapper;

	@Override
	public List<Notification> getNotifications(User receiver) {
		return notificationMapper.findByReceiver(receiver);
	}
	
	@Override
	public void sendNotificationsForPositionAssignment(int positionId) {
		String datetime = getCurrentDatetime();
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Committee committee = committeeMapper.findById(username).get();
		TraineeshipPosition position = traineeshipPositionMapper.findById(positionId).get();
		Student student = position.getStudent();
		Company company = position.getCompany();
		String message1 = "You have been assigned a position with title: " + position.getTitle() + "!";
		Notification notification1 = new Notification(datetime,committee,student,message1);
		String message2 = "Your position with title " + position.getTitle() + " has been assigned to student:  " + position.getStudent().getStudentName() + "!";
		Notification notification2 = new Notification(datetime,committee,company,message2);
		notificationMapper.save(notification1);
		notificationMapper.save(notification2);
	}
	
	@Override
	public void sendNotificationsForSupervisorAssignment(int positionId) {
		String datetime = getCurrentDatetime();
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Committee committee = committeeMapper.findById(username).get();
		TraineeshipPosition position = traineeshipPositionMapper.findById(positionId).get();
		Student student = position.getStudent();
		Company company = position.getCompany();
		Professor professor = position.getSupervisor();
		String message1 = "Your position with title " + position.getTitle() + " has as supervisor " + professor.getProfessorName() + "!";
		Notification notification1 = new Notification(datetime,committee,student,message1);
		String message2 = "Your position with title " + position.getTitle() + " has been assigned to supervisor:  " + professor.getProfessorName() + "!";
		Notification notification2 = new Notification(datetime,committee,company,message2);
		String message3 = "You have been assigned a position with title: " + position.getTitle() + "!";
		Notification notification3 = new Notification(datetime,committee,professor,message3);
		notificationMapper.save(notification1);
		notificationMapper.save(notification2);
		notificationMapper.save(notification3);
	}

	@Override
	public void sendNotificationsForPositionEnd(int positionId) {
		String datetime = getCurrentDatetime();
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Committee committee = committeeMapper.findById(username).get();
		TraineeshipPosition position = traineeshipPositionMapper.findById(positionId).get();
		String grade = String.valueOf(position.getPassFailGrade());
		if (grade.equals("true")) {
			grade = "Passed";
		} else grade = "Failed";
		Student student = position.getStudent();
		Company company = position.getCompany();
		Professor professor = position.getSupervisor();
		String message1 = "Your grade for the position with title " + position.getTitle() + " is: " + grade;
		Notification notification1 = new Notification(datetime,committee,student,message1);
		String message2 = "Your position with title " + position.getTitle() + " has been completed!";
		Notification notification2 = new Notification(datetime,committee,company,message2);
		Notification notification3 = new Notification(datetime,committee,professor,message2);
		notificationMapper.save(notification1);
		notificationMapper.save(notification2);
		notificationMapper.save(notification3);
	}

	@Override
	public void sendNotificationToCompanyForEvaluation(int positionId, int facilities,
			int guidance) {
		String datetime = getCurrentDatetime();
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Professor professor = professorMapper.findById(username).get();
		TraineeshipPosition position = traineeshipPositionMapper.findById(positionId).get();
		Company company = position.getCompany();
		String message = "Your position with title " + position.getTitle() + " has a new evaluation by " + professor.getProfessorName() + " with Guidance: " + guidance + ", Facilities: " + facilities;
		Notification notification = new Notification(datetime,professor,company,message);
		notificationMapper.save(notification);
	}

	@Override
	public void sendNotificationToStudentByProfessorForEvaluation(int positionId, int motivation,
			int effectiveness, int efficiency) {
		String datetime = getCurrentDatetime();
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Professor professor = professorMapper.findById(username).get();
		TraineeshipPosition position = traineeshipPositionMapper.findById(positionId).get();
		Student student = position.getStudent();
		String message = "Your position with title " + position.getTitle() + " has a new evaluation by " + professor.getProfessorName() + " with Motivation: " + motivation + ", Effectiveness: " + effectiveness + ", Efficiency: " + efficiency;
		Notification notification = new Notification(datetime,professor,student,message);
		notificationMapper.save(notification);
	}

	@Override
	public void sendNotificationToStudentByCompanyForEvaluation(int positionId, int motivation,
			int effectiveness, int efficiency) {
		String datetime = getCurrentDatetime();
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Company company = companyMapper.findById(username).get();
		TraineeshipPosition position = traineeshipPositionMapper.findById(positionId).get();
		Student student = position.getStudent();
		String message = "Your position with title " + position.getTitle() + " has a new evaluation by " + company.getCompanyName() + " with Motivation: " + motivation + ", Effectiveness: " + effectiveness + ", Efficiency: " + efficiency;
		Notification notification = new Notification(datetime,company,student,message);
		notificationMapper.save(notification);
	}
	
	private String getCurrentDatetime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy,HH:mm:ss");
        String formattedDatetime = now.format(formatter);
        return formattedDatetime;
	}

}
