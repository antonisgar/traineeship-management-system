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

import myy803.traineeshipmanagement.domain.Notification;
import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.services.CompanyService;
import myy803.traineeshipmanagement.services.NotificationsService;

@Controller
@RequestMapping("/company")
public class CompanyController {

	@Autowired
	private CompanyService companyService;
	
	@Autowired
	private NotificationsService notificationsService;
	
	@GetMapping("/company-home")
	public String companyHome(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Company company = companyService.retrieveProfile(username);
		model.addAttribute("company", company);
	    return "/company/company-home";
	}
	
	@GetMapping("/go-to-update-profile")
	public String goToUpdateProfile(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Company company = companyService.retrieveProfile(username);
		model.addAttribute("company",company);
		return "/company/company-update-profile";
	}
	
	@GetMapping("/profile")
	public String goToProfile(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Company company = companyService.retrieveProfile(username);
		model.addAttribute("company",company);
		return "/company/company-profile";
	}
	
	@GetMapping("/offered-positions")
	public String getOfferedPositions(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Company company = companyService.retrieveProfile(username);
		List<TraineeshipPosition> offeredPositions = companyService.retrieveOfferedPositions(company);
		model.addAttribute("positions",offeredPositions);
		return "/company/company-offered-positions";
	}
	
	@GetMapping("/assigned-positions")
	public String getAssignedPositions(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Company company = companyService.retrieveProfile(username);
		List<TraineeshipPosition> assignedPositions = companyService.retrieveAssignedPositions(company);
		model.addAttribute("positions",assignedPositions);
		return "/company/company-assigned-positions";
	}
	
	@GetMapping("/go-to-add-position")
	public String goTopAddPosition(Model model) {
		model.addAttribute("position", new TraineeshipPosition());
		return "/company/company-new-position";
	}
	
	@PostMapping("/update-profile")
	public String updateProfile(@ModelAttribute("company") Company company, Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Company dbCompany = companyService.retrieveProfile(username);
		dbCompany.setCompanyName(company.getCompanyName());
		dbCompany.setCompanyLocation(company.getCompanyLocation());
		companyService.saveProfile(dbCompany);
		return "redirect:/company/company-home";
	}
	
	@PostMapping("/add-position")
	public String addPosition(@ModelAttribute("position") TraineeshipPosition position, Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Company dbCompany = companyService.retrieveProfile(username);
		TraineeshipPosition newPosition = new TraineeshipPosition();
		newPosition.setTitle(position.getTitle());
		newPosition.setDescription(position.getDescription());
		newPosition.setFromDate(position.getFromDate());
		newPosition.setToDate(position.getToDate());
		newPosition.setTopics(position.getTopics());
		newPosition.setSkills(position.getSkills());
		newPosition.setCompany(dbCompany);
		System.out.println(dbCompany.getCompanyName());
		companyService.createNewPosition(newPosition);
		return "redirect:/company/company-home";
	}
	
	@GetMapping("/show-position-details")
	public String showPositionDetails(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = companyService.retrievePositionById(positionId);
		model.addAttribute("position",position);
		return "/company/company-position-details";
	}
	
	@GetMapping("/show-student-details")
	public String showStudentDetails(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = companyService.retrievePositionById(positionId);
		Student student = position.getStudent();
		model.addAttribute("student",student);
		return "/company/company-student-details";
	}
	
	@GetMapping("/show-supervisor-details")
	public String showSupervisorDetails(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = companyService.retrievePositionById(positionId);
		Professor supervisor = position.getSupervisor();
		model.addAttribute("professor",supervisor);
		return "/company/company-professor-details";
	}
	
	@GetMapping("/delete-offered-position")
	public String deleteOfferedPosition(@RequestParam("position_id") int positionId) {
		TraineeshipPosition position = companyService.retrievePositionById(positionId);
		companyService.deletePosition(position);
		return "redirect:/company/offered-positions";
	}
	
	@GetMapping("/go-to-evaluate-student")
	public String goToEvaluateStudent(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = companyService.retrievePositionById(positionId);
		model.addAttribute("position",position);
		model.addAttribute("evaluation",new StudentEvaluation());
		return "/company/company-evaluate-student";
	}
	
	@PostMapping("/evaluate-student")
	public String evaluateStudent(@ModelAttribute("evaluation") StudentEvaluation evaluation, @RequestParam("position_id") int positionId) {
		TraineeshipPosition position = companyService.retrievePositionById(positionId);
		companyService.evaluateStudent(position, evaluation.getMotivation(),evaluation.getEffectiveness(),evaluation.getEfficiency());
		notificationsService.sendNotificationToStudentByCompanyForEvaluation(positionId,evaluation.getMotivation(),evaluation.getEffectiveness(),evaluation.getEfficiency());
		return "redirect:/company/company-home";
	}
	
	@GetMapping("/show-notifications")
	public String showNotifications(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Company company = companyService.retrieveProfile(username);
		List<Notification> notifications = notificationsService.getNotifications(company);
		model.addAttribute("notifications",notifications);
		return "company/company-notifications";
	}
	
}