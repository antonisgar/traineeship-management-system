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

import myy803.traineeshipmanagement.domain.CompanyEvaluation;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.mappers.ProfessorMapper;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;
import myy803.traineeshipmanagement.services.ProfessorServiceImpl;

@ExtendWith(MockitoExtension.class)
public class ProfessorServiceImplTest {

	@Mock
	private BCryptPasswordEncoder passwordEncoder;

	@Mock
	private ProfessorMapper professorMapper;

	@Mock
	private TraineeshipPositionMapper traineeshipPositionMapper;

	@InjectMocks
	private ProfessorServiceImpl professorService;

	@Test
	void testRetrieveProfile_ReturnsCorrectProfessor() {
	    Professor professor = new Professor();
	    professor.setUsername("testProfessor");
	    when(professorMapper.findByUsername("testProfessor")).thenReturn(Optional.of(professor));
	    Professor result = professorService.retrieveProfile("testProfessor");
	    assertNotNull(result);
	    assertEquals("testProfessor", result.getUsername());
	}
	
	@Test
	void testRetrieveProfile_ThrowsExceptionWhenNotFound() {
	    when(professorMapper.findByUsername("testProfessor")).thenReturn(Optional.empty());
	    assertThrows(NoSuchElementException.class, () -> {
	        professorService.retrieveProfile("testProfessor");
	    });
	}

	@Test
	void testSaveProfileNotEncoded() {
	    Professor professor = new Professor();
	    professor.setPassword("password");
	    when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
	    professorService.saveProfile(professor);
	    assertEquals("encodedPassword", professor.getPassword());
	    verify(professorMapper).save(professor);
	}

	@Test
	void testSaveProfileAlreadyEncoded() {
	    Professor professor = new Professor();
	    professor.setPassword("$2a$password");
	    professorService.saveProfile(professor);
	    verify(passwordEncoder, never()).encode(anyString());
	    verify(professorMapper).save(professor);
	}

	@Test
	void testUsernameExistsTrue() {
	    when(professorMapper.findByUsername("testProfessor")).thenReturn(Optional.of(new Professor()));
	    assertTrue(professorService.usernameExists("testProfessor"));
	}

	@Test
	void testUsernameExistsFalse() {
	    when(professorMapper.findByUsername("testProfessor")).thenReturn(Optional.empty());
	    assertFalse(professorService.usernameExists("testProfessor"));
	}
	
	@Test
	void testRetrievePositionByIdSuccess() {
	    TraineeshipPosition testPosition = new TraineeshipPosition();
	    when(traineeshipPositionMapper.findById(1)).thenReturn(Optional.of(testPosition));
	    TraineeshipPosition result = professorService.retrievePositionById(1);
	    assertSame(testPosition, result);
	}

	@Test
	void testRetrievePositionByIdFailure() {
	    when(traineeshipPositionMapper.findById(1)).thenReturn(Optional.empty());
	    assertThrows(NoSuchElementException.class, () -> {
	        professorService.retrievePositionById(1);
	    });
	}
	
	@Test
	void testRetrieveSupervisedPositions() {
	    Professor professor = new Professor();
	    TraineeshipPosition testPositionActive = new TraineeshipPosition();
	    testPositionActive.setIsCompleted(false);
	    TraineeshipPosition testPositionCompleted = new TraineeshipPosition();
	    testPositionCompleted.setIsCompleted(true);
	    when(traineeshipPositionMapper.findBySupervisor(professor))
	        .thenReturn(List.of(testPositionActive, testPositionCompleted));
	    List<TraineeshipPosition> result = professorService.retrieveSupervisedPositions(professor);
	    assertEquals(1, result.size());
	    assertSame(testPositionActive, result.get(0));
	}
	
	@Test
	void testEvaluateStudent() {
	    TraineeshipPosition testPosition = new TraineeshipPosition();
	    testPosition.setStudentEvaluations(new ArrayList<>());
	    professorService.evaluateStudent(testPosition, 5, 5, 5);
	    List<StudentEvaluation> evaluations = testPosition.getStudentEvaluations();
	    StudentEvaluation evaluation = evaluations.get(0);
	    assertEquals(5, evaluation.getMotivation());
	    assertEquals(5, evaluation.getEffectiveness());
	    assertEquals(5, evaluation.getEfficiency());
	    assertSame(testPosition, evaluation.getTraineeshipPosition());
	    verify(traineeshipPositionMapper).save(testPosition);
	}

	@Test
	void testEvaluateCompany() {
	    TraineeshipPosition testPosition = new TraineeshipPosition();
	    testPosition.setCompanyEvaluations(new ArrayList<>());
	    professorService.evaluateCompany(testPosition, 5, 5);
	    List<CompanyEvaluation> evaluations = testPosition.getCompanyEvaluations();
	    assertEquals(1, evaluations.size());
	    CompanyEvaluation evaluation = evaluations.get(0);
	    assertEquals(5, evaluation.getFacilities());
	    assertEquals(5, evaluation.getGuidance());
	    assertSame(testPosition, evaluation.getTraineeshipPosition());
	    verify(traineeshipPositionMapper).save(testPosition);
	}
	
}