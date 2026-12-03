package myy803.traineeshipmanagement.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import myy803.traineeshipmanagement.domain.Committee;
import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.Role;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.services.CommitteeService;
import myy803.traineeshipmanagement.services.CompanyService;
import myy803.traineeshipmanagement.services.ProfessorService;
import myy803.traineeshipmanagement.services.StudentService;


@Controller
@RequestMapping("/authentication")
public class AuthenticationController {
	
	@Autowired
	private StudentService studentService;
	
	@Autowired
	private CompanyService companyService;
	
	@Autowired
	private ProfessorService professorService;
	
	@Autowired
	private CommitteeService committeeService;
	
	@GetMapping("/go-to-login")
	public String goToLogin() {
		return "/authentication/login";
	}
	
	@GetMapping("/go-to-register")
	public String goToRegister(Model model) {
		return "/authentication/register";
	}
	
	@PostMapping("/save")
    public String registerUser(
    		@RequestParam String username,
    		@RequestParam String password,
    		@RequestParam Role role,
    		Model model)
	{
		
		if (usernameExists(username)) {
			model.addAttribute("error_register","Username already exists. Try login instead");
			return "authentication/login";
		}
		
		switch (role) {
			case STUDENT -> {
				Student student = new Student();
				student.setUsername(username);
				student.setPassword(password);
				student.setRole(role);
				studentService.saveProfile(student);
			}
			case COMPANY -> {
				Company company = new Company();
				company.setUsername(username);
				company.setPassword(password);
				company.setRole(role);
				companyService.saveProfile(company);
			}
			case PROFESSOR -> {
				Professor professor = new Professor();
				professor.setUsername(username);
				professor.setPassword(password);
				professor.setRole(role);
				professorService.saveProfile(professor);
			}
			case COMMITTEE -> {
				Committee committee = new Committee();
				committee.setUsername(username);
				committee.setPassword(password);
				committee.setRole(role);
				committeeService.saveProfile(committee);
			}
		}

        return "authentication/login";
    }
	
	private boolean usernameExists(String username) {
	    return studentService.usernameExists(username)
	        || companyService.usernameExists(username)
	        || professorService.usernameExists(username)
	        || committeeService.usernameExists(username);
	}
	
}