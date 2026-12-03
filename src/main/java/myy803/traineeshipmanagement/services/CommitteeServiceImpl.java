package myy803.traineeshipmanagement.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import myy803.traineeshipmanagement.domain.Committee;
import myy803.traineeshipmanagement.domain.CompanyEvaluation;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.mappers.CommitteeMapper;
import myy803.traineeshipmanagement.mappers.CompanyEvaluationMapper;
import myy803.traineeshipmanagement.mappers.ProfessorMapper;
import myy803.traineeshipmanagement.mappers.StudentEvaluationMapper;
import myy803.traineeshipmanagement.mappers.StudentMapper;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;
import myy803.traineeshipmanagement.strategies.PositionsSearchFactory;
import myy803.traineeshipmanagement.strategies.PositionsSearchStrategy;
import myy803.traineeshipmanagement.strategies.SupervisorAssignmentFactory;
import myy803.traineeshipmanagement.strategies.SupervisorAssignmentStrategy;

@Service
public class CommitteeServiceImpl implements CommitteeService {

	@Autowired
	private BCryptPasswordEncoder bCryptPasswordEncoder;
	
	@Autowired
	private CommitteeMapper committeeMapper;
	
	@Autowired
	private TraineeshipPositionMapper traineeshipPositionMapper;
	
	@Autowired
	private ProfessorMapper professorMapper;
	
	@Autowired
	private StudentMapper studentMapper;
	
	@Autowired
	private StudentEvaluationMapper studentEvaluationMapper;
	
	@Autowired
	private CompanyEvaluationMapper companyEvaluationMapper;

	@Autowired
	private PositionsSearchFactory positionsSearchFactory;
	
	@Autowired
	private SupervisorAssignmentFactory supervisorAssignmentFactory;
	
	@Override
	public Committee retrieveProfile(String username) {
		Optional<Committee> committee = committeeMapper.findByUsername(username);	
		return committee.get();
	}

	@Override
	public void saveProfile(Committee committee) {
	    String rawPassword = committee.getPassword();
	    if (!rawPassword.startsWith("$2a$") && !rawPassword.startsWith("$2b$")) {
	        String encodedPassword = bCryptPasswordEncoder.encode(rawPassword);
	        committee.setPassword(encodedPassword);
	    }
	    committeeMapper.save(committee);
	}
	
	@Override
	public boolean usernameExists(String username) {
		Optional<Committee> storedCommittee = committeeMapper.findByUsername(username);
		return storedCommittee.isPresent();
	}

	@Override
	public List<TraineeshipPosition> retrieveAvailablePositions(String studentUsername, String strategy) {
		PositionsSearchStrategy searchStrategy = positionsSearchFactory.create(strategy);
		List<TraineeshipPosition> positions = searchStrategy.search(studentUsername);
		return positions;
	}
	
	@Override
	public List<Student> retrieveApplicantStudents() {
		List<Student> applicantStudents = studentMapper.findByLookingForTraineeship(true);
		return applicantStudents;
	}

	@Override
	public List<TraineeshipPosition> retrieveInProgressApplications() {
		List<TraineeshipPosition> applications = traineeshipPositionMapper.findBySupervisor(null);
		List<TraineeshipPosition> inProgressApplications = new ArrayList<>();
		for (TraineeshipPosition application:applications) {
			if (application.getStudent() != null) {
				inProgressApplications.add(application);
			}
		}
		return inProgressApplications;
	}

	@Override
	public List<TraineeshipPosition> retrieveRunningPositions() {
		List<TraineeshipPosition> positions = traineeshipPositionMapper.findAll();
		List<TraineeshipPosition> inProgressPositions = new ArrayList<>();
		for (TraineeshipPosition position:positions) {
			if (position.getSupervisor() != null && position.getIsCompleted() == false) {
				inProgressPositions.add(position);
			}
		}
		return inProgressPositions;
	}

	@Override
	public List<TraineeshipPosition> retrieveCompletedPositions() {
		List<TraineeshipPosition> positions = traineeshipPositionMapper.findByIsCompleted(true);
		return positions;
	}

	@Override
	public List<TraineeshipPosition> retrieveMatchingPositions(Student student) {
		List<TraineeshipPosition> positions = traineeshipPositionMapper.findAll();
		return positions;
	}

	@Override
	public List<Professor> retrieveMatchingProfessors(int positionId, String strategy) {
		SupervisorAssignmentStrategy assignmentStrategy = supervisorAssignmentFactory.create(strategy);		
		List<Professor> matchingProfessors = assignmentStrategy.assign(positionId);
		return matchingProfessors;
	}

	@Override
	public List<StudentEvaluation> retrieveStudentEvaluations(TraineeshipPosition position) {
		List<StudentEvaluation> studentEvaluations = studentEvaluationMapper.findByTraineeshipPosition(position);
		return studentEvaluations;
	}

	@Override
	public List<CompanyEvaluation> retrieveCompanyEvaluations(TraineeshipPosition position) {
		List<CompanyEvaluation> companyEvaluations = companyEvaluationMapper.findByTraineeshipPosition(position);
		return companyEvaluations;
	}

	@Override
	public TraineeshipPosition retrievePositionById(int id) {
		return traineeshipPositionMapper.findById(id).get();
	}
	
	@Override
	public Student retrieveStudentById(String username) {
		return studentMapper.findById(username).get();
	}
	
	@Override
	public Professor retrieveProfessorById(String username) {
		return professorMapper.findById(username).get();
	}
	
	@Override
	public void gradePosition(TraineeshipPosition position, boolean grade) {
		position.setPassFailGrade(grade);
		position.setIsCompleted(true);
		Student student = position.getStudent();
		student.setAssignedTraineeship(null);
		student.setLookingForTraineeship(true);
		studentMapper.save(student);
		traineeshipPositionMapper.save(position);
	}
	
	@Override
	public void assignPosition(int positionId, String studentUsername) {
		TraineeshipPosition position = traineeshipPositionMapper.findById(positionId).get();
		Student student = studentMapper.findById(studentUsername).get();
		student.setAssignedTraineeship(position);
		student.setLookingForTraineeship(false);
		position.setStudent(student);
		position.setIsAssigned(true);
		traineeshipPositionMapper.save(position);
		studentMapper.save(student);
	}
	
	@Override
	public void assignSupervisor(int positionId, String supervisorUsername) {
		TraineeshipPosition position = traineeshipPositionMapper.findById(positionId).get();
		Professor professor = professorMapper.findById(supervisorUsername).get();
		professor.addSupervisedPosition(position);
		position.setSupervisor(professor);
		traineeshipPositionMapper.save(position);
		professorMapper.save(professor);
	}

}