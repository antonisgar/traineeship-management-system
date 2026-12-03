package servicestests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.mappers.CompanyMapper;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;
import myy803.traineeshipmanagement.services.CompanyServiceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class CompanyServiceImplTest {

	@Mock
	private BCryptPasswordEncoder passwordEncoder;

	@Mock
	private CompanyMapper companyMapper;

	@Mock
	private TraineeshipPositionMapper traineeshipPositionMapper;
	
	@InjectMocks
	private CompanyServiceImpl companyService;
	
	@Test
	void testRetrieveProfilFound() {
	    Company company = new Company();
	    company.setUsername("testCompany");
	    when(companyMapper.findByUsername("testCompany")).thenReturn(Optional.of(company));
	    Company result = companyService.retrieveProfile("testCompany");
	    assertNotNull(result);
	    assertEquals("testCompany", result.getUsername());
	}

	@Test
	void testRetrieveProfileNotFound() {
	    when(companyMapper.findByUsername("testCompany")).thenReturn(Optional.empty());
	    assertThrows(NoSuchElementException.class, () -> {
	        companyService.retrieveProfile("testCompany");
	    });
	}
	
	@Test
	void testSaveProfileNotEncoded() {
	    Company company = new Company();
	    company.setPassword("password");
	    when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
	    companyService.saveProfile(company);
	    assertEquals("encodedPassword", company.getPassword());
	    verify(companyMapper).save(company);
	}

	@Test
	void testSaveProfileAlreadyEncoded() {
	    Company company = new Company();
	    company.setPassword("$2a$password");
	    companyService.saveProfile(company);
	    verify(passwordEncoder, never()).encode(anyString());
	    verify(companyMapper).save(company);
	}
	
	@Test
	void testUsernameExistsTrue() {
	    when(companyMapper.findByUsername("testCompany")).thenReturn(Optional.of(new Company()));
	    assertTrue(companyService.usernameExists("testCompany"));
	}

	@Test
	void testUsernameExistsFalse() {
	    when(companyMapper.findByUsername("testCompany")).thenReturn(Optional.empty());
	    assertFalse(companyService.usernameExists("testCompany"));
	}

	@Test
	void testCreateNewPosition() {
	    TraineeshipPosition position = new TraineeshipPosition();
	    companyService.createNewPosition(position);
	    verify(traineeshipPositionMapper).save(position);
	}
	
	@Test
	void testRetrieveOfferedPositions_ReturnsCorrectList() {
	    Company company = new Company();
	    TraineeshipPosition testPosition1 = new TraineeshipPosition();
	    TraineeshipPosition testPosition2 = new TraineeshipPosition();
	    when(traineeshipPositionMapper.findByCompanyAndIsAssigned(company, false))
	        .thenReturn(List.of(testPosition1, testPosition2));
	    List<TraineeshipPosition> result = companyService.retrieveOfferedPositions(company);
	    assertTrue(result.contains(testPosition1));
	    assertTrue(result.contains(testPosition2));
	}
	
	@Test
	void testRetrieveAssignedPositions() {
	    Company company = new Company();
	    TraineeshipPosition testPositionActive = new TraineeshipPosition();
	    testPositionActive.setIsCompleted(false);
	    TraineeshipPosition testPositionCompleted = new TraineeshipPosition();
	    testPositionCompleted .setIsCompleted(true);
	    when(traineeshipPositionMapper.findByCompanyAndIsAssigned(company, true))
	        .thenReturn(List.of(testPositionActive , testPositionCompleted ));
	    List<TraineeshipPosition> result = companyService.retrieveAssignedPositions(company);
	    assertSame(testPositionActive, result.get(0));
	}
	
	@Test
	void testRetrievePositionByIdSuccess() {
	    TraineeshipPosition testPosition = new TraineeshipPosition();
	    when(traineeshipPositionMapper.findById(1)).thenReturn(Optional.of(testPosition));
	    TraineeshipPosition result = companyService.retrievePositionById(1);
	    assertSame(testPosition, result);
	}

	@Test
	void testRetrievePositionByIdFailure() {
	    when(traineeshipPositionMapper.findById(1)).thenReturn(Optional.empty());
	    assertThrows(NoSuchElementException.class, () -> {
	        companyService.retrievePositionById(1);
	    });
	}

	@Test
	void testDeletePosition_CallsDeleteOnMapper() {
	    TraineeshipPosition testPosition = new TraineeshipPosition();
	    companyService.deletePosition(testPosition);
	    verify(traineeshipPositionMapper).delete(testPosition);
	}
	
	@Test
	void testEvaluateStudent() {
	    TraineeshipPosition position = new TraineeshipPosition();
	    position.setStudentEvaluations(new ArrayList<>());
	    companyService.evaluateStudent(position, 5, 5, 5);
	    List<StudentEvaluation> evaluations = position.getStudentEvaluations();
	    StudentEvaluation evaluation = evaluations.get(0);
	    assertEquals(5, evaluation.getMotivation());
	    assertEquals(5, evaluation.getEffectiveness());
	    assertEquals(5, evaluation.getEfficiency());
	    assertSame(position, evaluation.getTraineeshipPosition());
	    verify(traineeshipPositionMapper).save(position);
	}

}
