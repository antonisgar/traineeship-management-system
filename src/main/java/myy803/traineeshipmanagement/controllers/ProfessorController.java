package myy803.traineeshipmanagement.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import myy803.traineeshipmanagement.domain.CompanyEvaluation;
import myy803.traineeshipmanagement.domain.Notification;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.services.NotificationsService;
import myy803.traineeshipmanagement.services.ProfessorService;

@Controller
@RequestMapping("/professor")
public class ProfessorController {

	@Autowired
	private ProfessorService professorService;
	
	@Autowired
	private NotificationsService notificationsService;
	
	@GetMapping("/professor-home")
	public String professorHome(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Professor professor = professorService.retrieveProfile(username);
		model.addAttribute("professor", professor);
	    return "professor/professor-home";
	}
	
	@GetMapping("/profile")
	public String profile(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Professor professor = professorService.retrieveProfile(username);
		model.addAttribute("professor",professor);
		return "/professor/professor-profile";
	}
	
	@GetMapping("/go-to-update-profile")
	public String goToUpdateProfile(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Professor professor = professorService.retrieveProfile(username);
		model.addAttribute("professor",professor);
		return "/professor/professor-update-profile";
	}
	
	@PostMapping("/update-profile")
	public String updateProfile(@ModelAttribute("professor") Professor professor, Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Professor dbProfessor = professorService.retrieveProfile(username);
		dbProfessor.setProfessorName(professor.getProfessorName());
		dbProfessor.setProfessorInterests(professor.getProfessorInterests());
		professorService.saveProfile(dbProfessor);
		return "redirect:/professor/professor-home";
	}
	
	@GetMapping("/supervised-positions")
	public String supervisedPositions(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Professor professor = professorService.retrieveProfile(username);
		List<TraineeshipPosition> supervisedPositionsList = professorService.retrieveSupervisedPositions(professor);
		model.addAttribute("positions",supervisedPositionsList);
		return "/professor/professor-supervised-positions";
	}
	
	@GetMapping("/show-position-details")
	public String showPositionDetails(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = professorService.retrievePositionById(positionId);
		model.addAttribute("position",position);
		return "/professor/professor-position-details";
	}
	
	@GetMapping("/go-to-evaluate-student")
	public String goToEvaluateStudent(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = professorService.retrievePositionById(positionId);
		model.addAttribute("position",position);
		model.addAttribute("evaluation",new StudentEvaluation());
		return "/professor/professor-evaluate-student";
	}
	
	@GetMapping("/go-to-evaluate-company")
	public String goToEvaluateCompany(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = professorService.retrievePositionById(positionId);
		model.addAttribute("position",position);
		model.addAttribute("evaluation",new CompanyEvaluation());
		return "/professor/professor-evaluate-company";
	}
	
	@PostMapping("/evaluate-student")
	public String evaluateStudent(@ModelAttribute("evaluation") StudentEvaluation evaluation, @RequestParam("position_id") int positionId) {
		TraineeshipPosition position = professorService.retrievePositionById(positionId);
		professorService.evaluateStudent(position, evaluation.getMotivation(),evaluation.getEffectiveness(),evaluation.getEfficiency());
		notificationsService.sendNotificationToStudentByProfessorForEvaluation(positionId,evaluation.getMotivation(),evaluation.getEffectiveness(),evaluation.getEfficiency());
		return "redirect:/professor/professor-home";
	}
	
	@PostMapping("/evaluate-company")
	public String evaluateCompany(@ModelAttribute("evaluation") CompanyEvaluation evaluation, @RequestParam("position_id") int positionId) {
		TraineeshipPosition position = professorService.retrievePositionById(positionId);
		professorService.evaluateCompany(position, evaluation.getFacilities(),evaluation.getGuidance());
		notificationsService.sendNotificationToCompanyForEvaluation(positionId,evaluation.getFacilities(),evaluation.getGuidance());
		return "redirect:/professor/professor-home";
	}
	
	@GetMapping("/show-notifications")
	public String showNotifications(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Professor professor = professorService.retrieveProfile(username);
		List<Notification> notifications = notificationsService.getNotifications(professor);
		model.addAttribute("notifications",notifications);
		return "professor/professor-notifications";
	}
	
}