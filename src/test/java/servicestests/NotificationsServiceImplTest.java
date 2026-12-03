package servicestests;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import myy803.traineeshipmanagement.domain.Committee;
import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.Notification;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.domain.User;
import myy803.traineeshipmanagement.mappers.CommitteeMapper;
import myy803.traineeshipmanagement.mappers.CompanyMapper;
import myy803.traineeshipmanagement.mappers.NotificationMapper;
import myy803.traineeshipmanagement.mappers.ProfessorMapper;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;
import myy803.traineeshipmanagement.services.NotificationsServiceImpl;

@ExtendWith(MockitoExtension.class)
public class NotificationsServiceImplTest {

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private ProfessorMapper professorMapper;

    @Mock
    private CompanyMapper companyMapper;

    @Mock
    private CommitteeMapper committeeMapper;

    @Mock
    private TraineeshipPositionMapper traineeshipPositionMapper;

    @InjectMocks
    private NotificationsServiceImpl notificationsService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
    
    @Test
    void testGetNotifications() {
        User testReceiver = new Student();
        Notification testNotification1 = new Notification();
        Notification testNotification2 = new Notification();
        when(notificationMapper.findByReceiver(testReceiver)).thenReturn(List.of(testNotification1, testNotification2 ));
        List<Notification> result = notificationsService.getNotifications(testReceiver);
        assertTrue(result.contains(testNotification1));
        assertTrue(result.contains(testNotification2));
    }

    @Test
    void testSendNotificationsForPositionAssignment() {
        int positionId = 1;
        String committeeUsername = "testCommittee";
        Committee committee = new Committee();
        committee.setUsername(committeeUsername);
        Student student = new Student();
        student.setStudentName("testStudent");
        Company company = new Company();
        TraineeshipPosition position = new TraineeshipPosition();
        position.setTitle("testTitle");
        position.setStudent(student);
        position.setCompany(company);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(committeeUsername);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
        when(committeeMapper.findById(committeeUsername)).thenReturn(Optional.of(committee));
        when(traineeshipPositionMapper.findById(positionId)).thenReturn(Optional.of(position));
        notificationsService.sendNotificationsForPositionAssignment(positionId);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper, times(2)).save(captor.capture());
        List<Notification> sent = captor.getAllValues();
        assertEquals(2, sent.size());
        assertSame(student, sent.get(0).getReceiver());
        assertSame(company, sent.get(1).getReceiver());
        assertTrue(sent.get(0).getMessage().contains("testTitle"));
        assertTrue(sent.get(1).getMessage().contains("testStudent"));
    }

    @Test
    void testSendNotificationsForSupervisorAssignment() {
        int positionId = 1;
        String committeeUsername = "testCommittee";
        Committee committee = new Committee();
        committee.setUsername(committeeUsername);
        Student student = new Student();
        student.setStudentName("testStudent");
        Company company = new Company();
        Professor professor = new Professor();
        professor.setProfessorName("testProfessor");
        TraineeshipPosition position = new TraineeshipPosition();
        position.setTitle("testTitle");
        position.setStudent(student);
        position.setCompany(company);
        position.setSupervisor(professor);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(committeeUsername);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
        when(committeeMapper.findById(committeeUsername)).thenReturn(Optional.of(committee));
        when(traineeshipPositionMapper.findById(positionId)).thenReturn(Optional.of(position));
        notificationsService.sendNotificationsForSupervisorAssignment(positionId);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper, times(3)).save(captor.capture());
        List<Notification> sent = captor.getAllValues();
        assertEquals(3, sent.size());
        assertSame(student, sent.get(0).getReceiver());
        assertSame(company, sent.get(1).getReceiver());
        assertSame(professor, sent.get(2).getReceiver());
        for (Notification n : sent) {
            assertTrue(n.getMessage().contains("testTitle"));
            assertTrue(n.getSender() instanceof Committee);
        }
    }

    @Test
    void testSendNotificationsForPositionEnd_SendsThreeNotifications() {
        int positionId = 1;
        String committeeUsername = "testCommittee";
        Committee committee = new Committee();
        committee.setUsername(committeeUsername);
        Student student = new Student();
        student.setStudentName("testStudent");
        Company company = new Company();
        Professor professor = new Professor();
        TraineeshipPosition position = new TraineeshipPosition();
        position.setTitle("testTitle");
        position.setStudent(student);
        position.setCompany(company);
        position.setSupervisor(professor);
        position.setPassFailGrade(true);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(committeeUsername);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
        when(committeeMapper.findById(committeeUsername)).thenReturn(Optional.of(committee));
        when(traineeshipPositionMapper.findById(positionId)).thenReturn(Optional.of(position));
        notificationsService.sendNotificationsForPositionEnd(positionId);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper, times(3)).save(captor.capture());
        List<Notification> sent = captor.getAllValues();
        assertEquals(3, sent.size());
        assertSame(student, sent.get(0).getReceiver());
        assertSame(company, sent.get(1).getReceiver());
        assertSame(professor, sent.get(2).getReceiver());
        for (Notification n : sent) {
            assertTrue(n.getMessage().contains("testTitle"));
        }
        assertTrue(sent.get(0).getMessage().contains("Passed"));
    }

    @Test
    void testSendNotificationToCompanyForEvaluation_SendsCorrectNotification() {
        int positionId = 1;
        String professorUsername = "testProfessor";
        Professor professor = new Professor();
        professor.setUsername(professorUsername);
        professor.setProfessorName("Dr. Test Professor");
        Company company = new Company();
        TraineeshipPosition position = new TraineeshipPosition();
        position.setTitle("testTitle");
        position.setCompany(company);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(professorUsername);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
        when(professorMapper.findById(professorUsername)).thenReturn(Optional.of(professor));
        when(traineeshipPositionMapper.findById(positionId)).thenReturn(Optional.of(position));
        notificationsService.sendNotificationToCompanyForEvaluation(positionId, 5, 5);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper).save(captor.capture());
        Notification sent = captor.getValue();
        assertSame(company, sent.getReceiver());
        assertSame(professor, sent.getSender());
        assertTrue(sent.getMessage().contains("testTitle"));
        assertTrue(sent.getMessage().contains("Guidance: 5"));
        assertTrue(sent.getMessage().contains("Facilities: 5"));
    }

    @Test
    void testSendNotificationToStudentByProfessorForEvaluation_SendsCorrectNotification() {
        int positionId = 1;
        String professorUsername = "testProfessor";
        Professor professor = new Professor();
        professor.setUsername(professorUsername);
        professor.setProfessorName("Dr. Test Professor");
        Student student = new Student();
        student.setStudentName("testStudent");
        TraineeshipPosition position = new TraineeshipPosition();
        position.setTitle("testTitle");
        position.setStudent(student);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(professorUsername);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
        when(professorMapper.findById(professorUsername)).thenReturn(Optional.of(professor));
        when(traineeshipPositionMapper.findById(positionId)).thenReturn(Optional.of(position));
        notificationsService.sendNotificationToStudentByProfessorForEvaluation(positionId, 5, 5, 5);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper).save(captor.capture());
        Notification sent = captor.getValue();
        assertSame(student, sent.getReceiver());
        assertSame(professor, sent.getSender());
        assertTrue(sent.getMessage().contains("testTitle"));
        assertTrue(sent.getMessage().contains("Motivation: 5"));
        assertTrue(sent.getMessage().contains("Effectiveness: 5"));
        assertTrue(sent.getMessage().contains("Efficiency: 5"));
    }

}