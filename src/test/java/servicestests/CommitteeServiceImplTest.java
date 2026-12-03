package servicestests;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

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
import myy803.traineeshipmanagement.services.CommitteeServiceImpl;
import myy803.traineeshipmanagement.strategies.PositionsSearchFactory;
import myy803.traineeshipmanagement.strategies.PositionsSearchStrategy;
import myy803.traineeshipmanagement.strategies.SupervisorAssignmentFactory;
import myy803.traineeshipmanagement.strategies.SupervisorAssignmentStrategy;

@ExtendWith(MockitoExtension.class)
public class CommitteeServiceImplTest {

	@Mock
	private BCryptPasswordEncoder passwordEncoder;
	
	@Mock
	private CommitteeMapper committeeMapper;
	
	@Mock
	private TraineeshipPositionMapper traineeshipPositionMapper;
	
	@Mock
	private ProfessorMapper professorMapper;
	
	@Mock
	private StudentMapper studentMapper;
	
	@Mock
	private StudentEvaluationMapper studentEvaluationMapper;
	
	@Mock
	private CompanyEvaluationMapper companyEvaluationMapper;
	
	@Mock
	private PositionsSearchFactory positionsSearchFactory;
	
	@Mock
	private SupervisorAssignmentFactory supervisorAssignmentFactory;
	
	@InjectMocks
	private CommitteeServiceImpl committeeService;
	
	@Test
	void testRetrieveProfile_ReturnsCorrectCommittee() {
	    Committee committee = new Committee();
	    committee.setUsername("testCommittee");
	    when(committeeMapper.findByUsername("testCommittee")).thenReturn(Optional.of(committee));
	    Committee result = committeeService.retrieveProfile("testCommittee");
	    assertNotNull(result);
	    assertEquals("testCommittee", result.getUsername());
	}

	@Test
	void testRetrieveProfileNotFound() {
	    when(committeeMapper.findByUsername("testCommittee")).thenReturn(Optional.empty());
	    assertThrows(NoSuchElementException.class, () -> {
	        committeeService.retrieveProfile("testCommittee");
	    });
	}
	
	@Test
	void testSaveProfileNotEncoded() {
	    Committee committee = new Committee();
	    committee.setPassword("password");
	    when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
	    committeeService.saveProfile(committee);
	    assertEquals("encodedPassword", committee.getPassword());
	    verify(committeeMapper).save(committee);
	}
	
	@Test
	void testSaveProfileAlreadyEncoded() {
	    Committee committee = new Committee();
	    committee.setPassword("$2a$password");
	    committeeService.saveProfile(committee);
	    verify(passwordEncoder, never()).encode(anyString());
	    verify(committeeMapper).save(committee);
	}

	@Test
	void testUsernameExistsTrue() {
	    when(committeeMapper.findByUsername("testCommittee")).thenReturn(Optional.of(new Committee()));
	    boolean exists = committeeService.usernameExists("testCommittee");
	    assertTrue(exists);
	}
	
	@Test
	void testUsernameExistsFalse() {
	    when(committeeMapper.findByUsername("testCommittee")).thenReturn(Optional.empty());
	    boolean exists = committeeService.usernameExists("testCommittee");
	    assertFalse(exists);
	}
	
	@Test
	void testRetrieveApplicantStudents() {
	    Student testStudent1 = new Student();
	    Student testStudent2 = new Student();
	    when(studentMapper.findByLookingForTraineeship(true))
	        .thenReturn(List.of(testStudent1, testStudent2));
	    List<Student> result = committeeService.retrieveApplicantStudents();
	    assertTrue(result.contains(testStudent1));
	    assertTrue(result.contains(testStudent2));
	}

	@Test
	void testRetrieveCompletedPositions() {
	    TraineeshipPosition testPosition1 = new TraineeshipPosition();
	    TraineeshipPosition testPosition2 = new TraineeshipPosition();
	    when(traineeshipPositionMapper.findByIsCompleted(true))
	        .thenReturn(List.of(testPosition1, testPosition2));
	    List<TraineeshipPosition> result = committeeService.retrieveCompletedPositions();
	    assertTrue(result.contains(testPosition1));
	    assertTrue(result.contains(testPosition2));
	}
	
	@Test
	void testRetrieveStudentEvaluations() {
	    TraineeshipPosition testPosition = new TraineeshipPosition();
	    StudentEvaluation evaluation = new StudentEvaluation();
	    when(studentEvaluationMapper.findByTraineeshipPosition(testPosition))
	        .thenReturn(List.of(evaluation));
	    List<StudentEvaluation> result = committeeService.retrieveStudentEvaluations(testPosition);
	    assertSame(evaluation, result.get(0));
	}

	@Test
	void testRetrieveCompanyEvaluations_ReturnsEvaluations() {
	    TraineeshipPosition testPosition = new TraineeshipPosition();
	    CompanyEvaluation evaluation = new CompanyEvaluation();
	    when(companyEvaluationMapper.findByTraineeshipPosition(testPosition))
	        .thenReturn(List.of(evaluation));
	    List<CompanyEvaluation> result = committeeService.retrieveCompanyEvaluations(testPosition);
	    assertSame(evaluation, result.get(0));
	}
	
	@Test
	void testRetrieveInProgressApplications() {
	    TraineeshipPosition withStudent = new TraineeshipPosition();
	    withStudent.setStudent(new Student());
	    TraineeshipPosition withoutStudent = new TraineeshipPosition();
	    withoutStudent.setStudent(null);
	    when(traineeshipPositionMapper.findBySupervisor(null))
	        .thenReturn(List.of(withStudent, withoutStudent));
	    List<TraineeshipPosition> result = committeeService.retrieveInProgressApplications();
	    assertEquals(1, result.size());
	    assertSame(withStudent, result.get(0));
	}
	
	@Test
	void testRetrieveRunningPositions() {
	    TraineeshipPosition withSupervisor = new TraineeshipPosition();
	    withSupervisor.setSupervisor(new Professor());
	    withSupervisor.setIsCompleted(false);
	    TraineeshipPosition withoutSupervisor = new TraineeshipPosition();
	    withoutSupervisor.setSupervisor(null);
	    withoutSupervisor.setIsCompleted(false);
	    TraineeshipPosition completed = new TraineeshipPosition();
	    completed.setSupervisor(new Professor());
	    completed.setIsCompleted(true);
	    when(traineeshipPositionMapper.findAll())
	        .thenReturn(List.of(withSupervisor, withoutSupervisor, completed));
	    List<TraineeshipPosition> result = committeeService.retrieveRunningPositions();
	    assertEquals(1, result.size());
	    assertSame(withSupervisor, result.get(0));
	}

	@Test
	void testRetrieveAvailablePositions() {
	    String strategyName = "testStrategy";
	    String studentUsername = "testStudent";
	    PositionsSearchStrategy strategyMock = mock(PositionsSearchStrategy.class);
	    TraineeshipPosition testPositions = new TraineeshipPosition();
	    List<TraineeshipPosition> mockResults = List.of(testPositions);
	    when(positionsSearchFactory.create(strategyName)).thenReturn(strategyMock);
	    when(strategyMock.search(studentUsername)).thenReturn(mockResults);
	    List<TraineeshipPosition> result = committeeService.retrieveAvailablePositions(studentUsername, strategyName);
	    assertSame(testPositions, result.get(0));
	}
	
	@Test
	void testRetrieveMatchingProfessors() {
	    String strategyName = "testStrategy";
	    int positionId = 1;
	    SupervisorAssignmentStrategy strategyMock = mock(SupervisorAssignmentStrategy.class);
	    Professor professor = new Professor();
	    List<Professor> mockProfessors = List.of(professor);
	    when(supervisorAssignmentFactory.create(strategyName)).thenReturn(strategyMock);
	    when(strategyMock.assign(positionId)).thenReturn(mockProfessors);
	    List<Professor> result = committeeService.retrieveMatchingProfessors(positionId, strategyName);
	    assertSame(professor, result.get(0));
	}
	
	@Test
	void testAssignPosition() {
	    int positionId = 1;
	    String username = "testStudent";
	    TraineeshipPosition position = new TraineeshipPosition();
	    Student student = new Student();
	    when(traineeshipPositionMapper.findById(positionId)).thenReturn(Optional.of(position));
	    when(studentMapper.findById(username)).thenReturn(Optional.of(student));
	    committeeService.assignPosition(positionId, username);
	    assertSame(position, student.getAssignedTraineeship());
	    assertFalse(student.getLookingForTraineeship());
	    assertSame(student, position.getStudent());
	    assertTrue(position.getIsAssigned());
	    verify(traineeshipPositionMapper).save(position);
	    verify(studentMapper).save(student);
	}
	
	@Test
	void testAssignSupervisor() {
	    int positionId = 1;
	    String username = "drsmith";
	    TraineeshipPosition position = new TraineeshipPosition();
	    Professor professor = new Professor();
	    professor.setSupervisedPositions(new ArrayList<>());
	    when(traineeshipPositionMapper.findById(positionId)).thenReturn(Optional.of(position));
	    when(professorMapper.findById(username)).thenReturn(Optional.of(professor));
	    committeeService.assignSupervisor(positionId, username);
	    assertTrue(professor.getSupervisedPositions().contains(position));
	    assertSame(professor, position.getSupervisor());
	    verify(traineeshipPositionMapper).save(position);
	    verify(professorMapper).save(professor);
	}
	
	@Test
	void testGradePosition() {
	    Student student = new Student();
	    student.setAssignedTraineeship(new TraineeshipPosition());
	    student.setLookingForTraineeship(false);
	    TraineeshipPosition position = new TraineeshipPosition();
	    position.setStudent(student);
	    committeeService.gradePosition(position, true);
	    assertTrue(position.getIsCompleted());
	    assertTrue(position.getPassFailGrade());
	    assertNull(student.getAssignedTraineeship());
	    assertTrue(student.getLookingForTraineeship());
	    verify(studentMapper).save(student);
	    verify(traineeshipPositionMapper).save(position);
	}


}