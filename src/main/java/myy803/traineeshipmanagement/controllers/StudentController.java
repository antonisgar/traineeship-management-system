package myy803.traineeshipmanagement.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import myy803.traineeshipmanagement.domain.LogbookReport;
import myy803.traineeshipmanagement.domain.Notification;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.services.NotificationsService;
import myy803.traineeshipmanagement.services.StudentService;

@Controller
@RequestMapping("/student")
public class StudentController {

	@Autowired
	private StudentService studentService;
	
	@Autowired
	private NotificationsService notificationsService;
	
	@GetMapping("/student-home")
	public String studentHome(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Student student = studentService.retrieveProfile(username);
		model.addAttribute("student", student);
	    return "/student/student-home";
	}
	
	@GetMapping("/go-to-update-profile")
	public String goToUpdateProfile(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Student student = studentService.retrieveProfile(username);
		model.addAttribute("student",student);
		return "/student/student-update-profile";
	}
	
	@GetMapping("/profile")
	public String goToProfile(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Student student = studentService.retrieveProfile(username);
		model.addAttribute("student",student);
		return "/student/student-profile";
	}
	
	@GetMapping("/logbook")
	public String goToLogbook(Model model) {
		List<LogbookReport> reports = studentService.retrieveLogbookReports();
		model.addAttribute("reports",reports);
		model.addAttribute("newReport",new LogbookReport());
		return "/student/student-logbook";
	}
	
	@GetMapping("/my-position")
	public String goToMyPosition(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Student student = studentService.retrieveProfile(username);
		TraineeshipPosition position = student.getAssignedTraineeship();
		model.addAttribute("position",position);
		return "/student/student-position-details";
	}

	@PostMapping("/update-profile")
	public String updateProfile(@ModelAttribute("student") Student student, Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Student dbStudent = studentService.retrieveProfile(username);
		dbStudent.setStudentName(student.getStudentName());
		dbStudent.setAM(student.getAM());
		dbStudent.setAvgGrade(student.getAvgGrade());
		dbStudent.setPreferedLocation(student.getPreferedLocation());
		dbStudent.setSkills(student.getSkills());
		dbStudent.setStudentInterests(student.getStudentInterests());
		dbStudent.setLookingForTraineeship(student.getLookingForTraineeship());
		studentService.saveProfile(dbStudent);
		return "redirect:/student/student-home";
	}
	
	@PostMapping("/add-logbook-report")
	public String addLogbookReport(@ModelAttribute("newReport") LogbookReport newReport) {
		studentService.addNewLogbookReport(newReport);
		return "redirect:/student/logbook";
	}
	
	@GetMapping("/show-notifications")
	public String showNotifications(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Student student = studentService.retrieveProfile(username);
		List<Notification> notifications = notificationsService.getNotifications(student);
		model.addAttribute("notifications",notifications);
		return "student/student-notifications";
	}
	
}