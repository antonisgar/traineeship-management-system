package myy803.traineeshipmanagement.services;

import myy803.traineeshipmanagement.domain.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private StudentService studentService;

    @Autowired
    private ProfessorService professorService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private CommitteeService committeeService;   

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {    	
        try {
            Student student = studentService.retrieveProfile(username);
            if (student != null) {
            	return student;
            }
        } 
        catch (Exception e) {
            System.out.println("Student not found." + e);
        }
        try {
            Professor professor = professorService.retrieveProfile(username);
            if (professor != null) {
            	return professor;
            }
        } 
        catch (Exception e) {
            System.out.println("Professor not found.");
        }
        try {
            Company company = companyService.retrieveProfile(username);
            if (company != null) {
                return company;
            }
        } 
        catch (Exception e) {
            System.out.println("Company not found.");
        }
        try {
            Committee committee = committeeService.retrieveProfile(username);
            if (committee != null) {
            	return committee;
            }
        } 
        catch (Exception e) {
            System.out.println("Committee not found.");
        }
        throw new UsernameNotFoundException("User not found: " + username);
    }
    
}