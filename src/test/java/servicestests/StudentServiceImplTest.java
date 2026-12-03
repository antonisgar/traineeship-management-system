package servicestests;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import myy803.traineeshipmanagement.domain.LogbookReport;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.mappers.LogbookReportMapper;
import myy803.traineeshipmanagement.mappers.StudentMapper;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;
import myy803.traineeshipmanagement.services.StudentServiceImpl;

@ExtendWith(MockitoExtension.class)
public class StudentServiceImplTest {

    @Mock
    private StudentMapper studentMapper;

    @Mock
    private TraineeshipPositionMapper traineeshipPositionMapper;

    @Mock
    private LogbookReportMapper logbookReportMapper;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentServiceImpl studentService;
	
    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
    
    @Test
    void testRetrieveProfileFound() {
        Student student = new Student();
        student.setUsername("testStudent");
        Mockito.when(studentMapper.findByUsername("testStudent"))
               .thenReturn(Optional.of(student));
        Student result = studentService.retrieveProfile("testStudent");
        Assertions.assertNotNull(result);
        Assertions.assertEquals("testStudent", result.getUsername());
    }
    
    @Test
    void testRetrieveProfileNotFound() {
        when(studentMapper.findByUsername("testStudent"))
            .thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> {
            studentService.retrieveProfile("testStudent");
        });
    }
    
    @Test
    void testSaveProfileNotEncoded() {
        Student student = new Student();
        student.setPassword("password");
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        studentService.saveProfile(student);
        assertEquals("encodedPassword", student.getPassword());
        verify(studentMapper).save(student);
    }

    @Test
    void testSaveProfileAlreadyEncoded() {
        Student student = new Student();
        student.setPassword("$2a$password");
        studentService.saveProfile(student);
        verify(passwordEncoder, never()).encode(anyString());
        verify(studentMapper).save(student);
    }

    @Test
    void testUsernameExistsTrue() {
        when(studentMapper.findByUsername("testStudent"))
            .thenReturn(Optional.of(new Student()));
        boolean result = studentService.usernameExists("testStudent");
        assertTrue(result);
    }

    @Test
    void testUsernameExistsFalse() {
        when(studentMapper.findByUsername("testStudent"))
            .thenReturn(Optional.empty());
        boolean result = studentService.usernameExists("testStudent");
        assertFalse(result);
    }
    
    @Test
    void testRetrieveLogbookReports() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("testStudent");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        Student student = new Student();
        TraineeshipPosition position = new TraineeshipPosition();
        student.setAssignedTraineeship(position);
        when(studentMapper.findByUsername("testStudent")).thenReturn(Optional.of(student));
        LogbookReport testReport1 = new LogbookReport();
        LogbookReport testReport2 = new LogbookReport();
        List<LogbookReport> mockReports = List.of(testReport1, testReport2);
        when(logbookReportMapper.findByTraineeshipPosition(position)).thenReturn(mockReports);
        List<LogbookReport> result = studentService.retrieveLogbookReports();
        assertSame(testReport1, result.get(0));
        assertSame(testReport2, result.get(1));
    }

    @Test
    void testAddNewLogbookReport_SavesAllEntitiesCorrectly() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("testStudent");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        Student student = new Student();
        student.setUsername("testStudentjohn");
        TraineeshipPosition position = new TraineeshipPosition();
        position.setStudentLogbook(new ArrayList<>());
        when(studentMapper.findByUsername("testStudent")).thenReturn(Optional.of(student));
        when(traineeshipPositionMapper.findByStudent(student)).thenReturn(Optional.of(position));
        LogbookReport report = new LogbookReport();
        studentService.addNewLogbookReport(report);
        String expectedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        assertEquals(expectedDate, report.getDate());
        assertSame(position, report.getTraineeshipPosition());
        verify(logbookReportMapper).save(report);
        verify(traineeshipPositionMapper).save(position);
        verify(studentMapper).save(student);
    }

}