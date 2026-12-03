package myy803.traineeshipmanagement.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import myy803.traineeshipmanagement.domain.LogbookReport;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.mappers.LogbookReportMapper;
import myy803.traineeshipmanagement.mappers.StudentMapper;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;

@Service
public class StudentServiceImpl implements StudentService {

	@Autowired
	private BCryptPasswordEncoder bCryptPasswordEncoder;
	
	@Autowired
	private StudentMapper studentMapper;
	
	@Autowired
	private TraineeshipPositionMapper traineeshipPositionMapper;
	
	@Autowired
	private LogbookReportMapper logbookReportMapper;
	
	@Override
	public Student retrieveProfile(String username) {
		Optional<Student> student = studentMapper.findByUsername(username);
		return student.get();
	}

	@Override
	public void saveProfile(Student student) {
	    String rawPassword = student.getPassword();
	    if (!rawPassword.startsWith("$2a$") && !rawPassword.startsWith("$2b$")) {
	        String encodedPassword = bCryptPasswordEncoder.encode(rawPassword);
	        student.setPassword(encodedPassword);
	    }
	    studentMapper.save(student);
	}
	
	@Override
	public boolean usernameExists(String username) {
		Optional<Student> storedStudent = studentMapper.findByUsername(username);
		return storedStudent.isPresent();
	}

	@Override
	public List<LogbookReport> retrieveLogbookReports() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();	
		String username = authentication.getName();
		Student student = studentMapper.findByUsername(username).get();
		TraineeshipPosition position = student.getAssignedTraineeship();
		List<LogbookReport> logbookReports = logbookReportMapper.findByTraineeshipPosition(position);
		return logbookReports;
	}

	@Override
	public void addNewLogbookReport(LogbookReport report) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();	
		String username = authentication.getName();
		Student student = studentMapper.findByUsername(username).get();
		String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		report.setDate(currentDate);
		TraineeshipPosition position = traineeshipPositionMapper.findByStudent(student).get();
		position.addLogbookReport(report);
		report.setTraineeshipPosition(position);
		logbookReportMapper.save(report);
		traineeshipPositionMapper.save(position);
		studentMapper.save(student);
	}

}