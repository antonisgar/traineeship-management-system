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

import myy803.traineeshipmanagement.domain.Committee;
import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.CompanyEvaluation;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.services.CommitteeService;
import myy803.traineeshipmanagement.services.NotificationsService;

@Controller
@RequestMapping("/committee")
public class CommitteeController {

	@Autowired
	private CommitteeService committeeService;
	
	@Autowired
	private NotificationsService notificationsService;

	@GetMapping("/committee-home")
	public String committeeHome(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Committee committee = committeeService.retrieveProfile(username);
		model.addAttribute("committee", committee);
	    return "committee/committee-home";
	}
	
	@GetMapping("/go-to-update-profile")
	public String goToUpdateProfile(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Committee committee = committeeService.retrieveProfile(username);
		model.addAttribute("committee",committee);
		return "/committee/committee-update-profile";
	}
	
	@GetMapping("/profile")
	public String profile(Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Committee committee = committeeService.retrieveProfile(username);
		model.addAttribute("committee",committee);
		return "/committee/committee-profile";
	}
	
	@GetMapping("/applicant-students")
	public String applicantStudents(Model model) {
		List<Student> applicantStudentsList = committeeService.retrieveApplicantStudents();
		model.addAttribute("students",applicantStudentsList);
		return "/committee/committee-student-applications";
	}
	
	@GetMapping("/in-progress-applications")
	public String inProgressApplications(Model model) {
		List<TraineeshipPosition> inProgressApplicationsList = committeeService.retrieveInProgressApplications();
		model.addAttribute("positions",inProgressApplicationsList);
		return "/committee/committee-in-progress-applications";
	}
	
	@GetMapping("/running-positions")
	public String runningPositions(Model model) {
		List<TraineeshipPosition> runningPositionsList = committeeService.retrieveRunningPositions();
		model.addAttribute("positions",runningPositionsList);
		return "/committee/committee-running-positions";
	}
	
	@GetMapping("/completed-positions")
	public String completedPositions(Model model) {
		List<TraineeshipPosition> completedPositionsList = committeeService.retrieveCompletedPositions();
		model.addAttribute("positions",completedPositionsList);
		return "/committee/committee-completed-positions";
	}
	
	@PostMapping("/update-profile")
	public String updateProfile(@ModelAttribute("committee") Committee committee, Model model) {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		Committee dbCommittee = committeeService.retrieveProfile(username);
		dbCommittee.setCommitteeName(committee.getCommitteeName());
		committeeService.saveProfile(dbCommittee);
		return "redirect:/committee/committee-home";
	}	
	
	@GetMapping("/show-student-details")
	public String showStudentDetails(@RequestParam("student_id") String username, Model model) {
		Student student = committeeService.retrieveStudentById(username);
		model.addAttribute("student",student);
		return "committee/committee-student-details";
	}
	
	@GetMapping("/show-positions")
	public String showAvailablePositions(@RequestParam("student_id") String username, @RequestParam(value = "strategy") String strategy, Model model) {
		Student student = committeeService.retrieveStudentById(username);
		List<TraineeshipPosition> positions = committeeService.retrieveAvailablePositions(username,strategy);
		model.addAttribute("positions",positions);
		model.addAttribute("student",student);
		return "/committee/committee-assign-position";
	}
	
	@GetMapping("/show-position-details")
	public String showPositionDetails(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = committeeService.retrievePositionById(positionId);
		model.addAttribute("position",position);
		return "/committee/committee-position-details";
	}
	
	@GetMapping("/assign-position")
	public String assignPosition(@RequestParam("position_id") int positionId, @RequestParam("student_id") String username) {
		committeeService.assignPosition(positionId, username);
		notificationsService.sendNotificationsForPositionAssignment(positionId);
		return "redirect:/committee/committee-home";
	}

	@GetMapping("/show-supervisors")
	public String showSupervisors(@RequestParam("position_id") int positionId,
            @RequestParam(value = "strategy") String strategy,
            Model model) {
		TraineeshipPosition position = committeeService.retrievePositionById(positionId);
		List<Professor> professors = committeeService.retrieveMatchingProfessors(positionId,strategy);
		model.addAttribute("professors",professors);
		model.addAttribute("position",position);
		return "/committee/committee-assign-professor";
	}
	
	@GetMapping("/show-supervisor-details")
	public String showSupervisorDetails(@RequestParam("professor_id") String username, Model model) {
		Professor supervisor = committeeService.retrieveProfessorById(username);
		model.addAttribute("professor",supervisor);
		return "committee/committee-professor-details";
	}
	
	@GetMapping("/assign-supervisor")
	public String assignSupervisor(@RequestParam("position_id") int positionId, @RequestParam("professor_id") String username) {
		committeeService.assignSupervisor(positionId, username);
		notificationsService.sendNotificationsForSupervisorAssignment(positionId);
		return "redirect:/committee/committee-home";
	}
	
	@GetMapping("/show-company-details")
	public String showCompanyDetails(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = committeeService.retrievePositionById(positionId);
		Company company = position.getCompany();
		model.addAttribute("company",company);
		return "committee/committee-company-details";
	}
	
	@GetMapping("/show-student-evaluations")
	public String showStudentEvaluations(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = committeeService.retrievePositionById(positionId);
		List<StudentEvaluation> evaluations = committeeService.retrieveStudentEvaluations(position);
		model.addAttribute("position",position);
		model.addAttribute("evaluations",evaluations);
		return "/committee/committee-student-evaluations";
	}
	
	@GetMapping("/show-company-evaluations")
	public String showCompanyEvaluations(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = committeeService.retrievePositionById(positionId);
		List<CompanyEvaluation> evaluations = committeeService.retrieveCompanyEvaluations(position);
		model.addAttribute("position",position);
		model.addAttribute("evaluations",evaluations);
		return "/committee/committee-company-evaluations";
	}
	
	@GetMapping("/go-to-assign-grade")
	public String goToAssignGrade(@RequestParam("position_id") int positionId, Model model) {
		TraineeshipPosition position = committeeService.retrievePositionById(positionId);
		model.addAttribute("position",position);
		return "committee/committee-assign-grade";
	}
	
	@PostMapping("/assign-grade")
	public String assignGrade(@RequestParam("pass") boolean pass, @RequestParam("position_id") int positionId) {
		TraineeshipPosition position = committeeService.retrievePositionById(positionId);
		committeeService.gradePosition(position, pass);
		notificationsService.sendNotificationsForPositionEnd(positionId);
		return "redirect:/committee/committee-home";
	}
	
}