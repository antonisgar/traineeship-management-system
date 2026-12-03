package controllerstests;

import static org.mockito.Mockito.*;
import org.springframework.test.context.ContextConfiguration;
import myy803.traineeshipmanagement.TraineeshipmanagementApplication;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.util.List;
import myy803.traineeshipmanagement.controllers.StudentController;
import myy803.traineeshipmanagement.domain.LogbookReport;
import myy803.traineeshipmanagement.domain.Notification;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.services.NotificationsService;
import myy803.traineeshipmanagement.services.StudentService;

@WebMvcTest(StudentController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = TraineeshipmanagementApplication.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @MockBean
    private NotificationsService notificationsService;

    @BeforeEach
    void setupSecurityContext() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("testStudent");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
    
    @Test
    void testStudentHome() throws Exception {
        Student student = new Student();
        student.setUsername("testStudent");
        when(studentService.retrieveProfile("testStudent")).thenReturn(student);
        mockMvc.perform(get("/student/student-home"))
            .andExpect(status().isOk())
            .andExpect(view().name("/student/student-home"))
            .andExpect(model().attributeExists("student"))
            .andExpect(model().attribute("student", student));
    }
    
    @Test
    void testGoToUpdateProfile() throws Exception {
        Student student = new Student();
        student.setUsername("testStudent");
        when(studentService.retrieveProfile("testStudent")).thenReturn(student);
        mockMvc.perform(get("/student/go-to-update-profile"))
            .andExpect(status().isOk())
            .andExpect(view().name("/student/student-update-profile"))
            .andExpect(model().attributeExists("student"))
            .andExpect(model().attribute("student", student));
    }
    
    @Test
    void testGoToProfile() throws Exception {
        Student student = new Student();
        student.setUsername("john");

        when(studentService.retrieveProfile("testStudent")).thenReturn(student);

        mockMvc.perform(get("/student/profile"))
            .andExpect(status().isOk())
            .andExpect(view().name("/student/student-profile"))
            .andExpect(model().attributeExists("student"))
            .andExpect(model().attribute("student", student));
    }
    
    @Test
    void testGoToMyPosition() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        Student student = new Student();
        student.setAssignedTraineeship(position);
        when(studentService.retrieveProfile("testStudent")).thenReturn(student);
        mockMvc.perform(get("/student/my-position"))
            .andExpect(status().isOk())
            .andExpect(view().name("/student/student-position-details"))
            .andExpect(model().attributeExists("position"))
            .andExpect(model().attribute("position", position));
    }
    
    @Test
    void testGoToLogbook() throws Exception {
        LogbookReport report = new LogbookReport();
        when(studentService.retrieveLogbookReports()).thenReturn(List.of(report));
        mockMvc.perform(get("/student/logbook"))
            .andExpect(status().isOk())
            .andExpect(view().name("/student/student-logbook"))
            .andExpect(model().attributeExists("reports"))
            .andExpect(model().attributeExists("newReport"));
    }

    @Test
    void testAddLogbookReport() throws Exception {
        mockMvc.perform(post("/student/add-logbook-report")
                .flashAttr("newReport", new LogbookReport()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/student/logbook"));
        verify(studentService).addNewLogbookReport(any(LogbookReport.class));
    }

    @Test
    void testShowNotifications() throws Exception {
        Student student = new Student();
        student.setUsername("testStudent");
        Notification notif = new Notification();
        when(studentService.retrieveProfile("john")).thenReturn(student);
        when(notificationsService.getNotifications(student)).thenReturn(List.of(notif));
        mockMvc.perform(get("/student/show-notifications"))
            .andExpect(status().isOk())
            .andExpect(view().name("student/student-notifications"))
            .andExpect(model().attributeExists("notifications"));
    }

}