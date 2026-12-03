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
import myy803.traineeshipmanagement.controllers.ProfessorController;
import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.CompanyEvaluation;
import myy803.traineeshipmanagement.domain.Notification;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.services.NotificationsService;
import myy803.traineeshipmanagement.services.ProfessorService;

@WebMvcTest(ProfessorController.class)
@ContextConfiguration(classes = TraineeshipmanagementApplication.class)
@AutoConfigureMockMvc(addFilters = false)
class ProfessorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProfessorService professorService;

    @MockBean
    private NotificationsService notificationsService;

    @BeforeEach
    void setupSecurityContext() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("testProfessor");
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testProfessorHome() throws Exception {
        Professor professor = new Professor();
        professor.setUsername("testProfessor");
        when(professorService.retrieveProfile("testProfessor")).thenReturn(professor);
        mockMvc.perform(get("/professor/professor-home"))
            .andExpect(status().isOk())
            .andExpect(view().name("professor/professor-home"))
            .andExpect(model().attributeExists("professor"));
    }
    
    @Test
    void testProfile() throws Exception {
        Professor professor = new Professor();
        when(professorService.retrieveProfile("testProfessor")).thenReturn(professor);
        mockMvc.perform(get("/professor/profile"))
            .andExpect(status().isOk())
            .andExpect(view().name("/professor/professor-profile"))
            .andExpect(model().attributeExists("professor"));
    }

    @Test
    void testUpdateProfile() throws Exception {
        Professor dbProfessor = new Professor();
        dbProfessor.setUsername("testProfessor");
        when(professorService.retrieveProfile("testProfessor")).thenReturn(dbProfessor);
        Professor form = new Professor();
        form.setProfessorName("Test Name");
        form.setProfessorInterests("Test Interests");
        mockMvc.perform(post("/professor/update-profile")
                .flashAttr("professor", form))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/professor/professor-home"));
        verify(professorService).saveProfile(any(Professor.class));
    }

    @Test
    void testSupervisedPositions				() throws Exception {
        Professor prof = new Professor();
        when(professorService.retrieveProfile("testProfessor")).thenReturn(prof);
        when(professorService.retrieveSupervisedPositions(prof)).thenReturn(List.of(new TraineeshipPosition()));
        mockMvc.perform(get("/professor/supervised-positions"))
            .andExpect(status().isOk())
            .andExpect(view().name("/professor/professor-supervised-positions"))
            .andExpect(model().attributeExists("positions"));
    }
    
    @Test
    void testShowPositionDetails() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        Student student = new Student();
        student.setStudentName("Test Student");
        position.setStudent(student);
        when(professorService.retrievePositionById(1)).thenReturn(position);
        mockMvc.perform(get("/professor/show-position-details")
                .param("position_id", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("/professor/professor-position-details"))
            .andExpect(model().attributeExists("position"));
    }		
    
    @Test
    void testGoToEvaluateStudent_ReturnsForm() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        Student student = new Student();
        student.setStudentName("Test Student");
        position.setStudent(student);
        when(professorService.retrievePositionById(1)).thenReturn(position);
        mockMvc.perform(get("/professor/go-to-evaluate-student")
                .param("position_id", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("/professor/professor-evaluate-student"))
            .andExpect(model().attributeExists("position"))
            .andExpect(model().attributeExists("evaluation"));
    }

    @Test
    void testEvaluateStudent() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        when(professorService.retrievePositionById(1)).thenReturn(position);
        StudentEvaluation eval = new StudentEvaluation(5, 5, 5);
        mockMvc.perform(post("/professor/evaluate-student")
                .param("position_id", "1")
                .flashAttr("evaluation", eval))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/professor/professor-home"));
        verify(professorService).evaluateStudent(position, 5, 5, 5);
        verify(notificationsService).sendNotificationToStudentByProfessorForEvaluation(1, 5, 5, 5);
    }
    
    @Test
    void testGoToEvaluateCompany() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        Company company = new Company();
        company.setCompanyName("Test Company");
        position.setCompany(company);
        when(professorService.retrievePositionById(1)).thenReturn(position);
        mockMvc.perform(get("/professor/go-to-evaluate-company")
                .param("position_id", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("/professor/professor-evaluate-company"))
            .andExpect(model().attributeExists("position"))
            .andExpect(model().attributeExists("evaluation"));
    }
    
    @Test
    void testEvaluateCompany() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        when(professorService.retrievePositionById(1)).thenReturn(position);
        CompanyEvaluation eval = new CompanyEvaluation(10, 9);
        mockMvc.perform(post("/professor/evaluate-company")
                .param("position_id", "1")
                .flashAttr("evaluation", eval))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/professor/professor-home"));

        verify(professorService).evaluateCompany(position, 10, 9);
        verify(notificationsService).sendNotificationToCompanyForEvaluation(1, 10, 9);
    }
    
    @Test
    void testShowNotifications() throws Exception {
        Professor professor = new Professor();
        when(professorService.retrieveProfile("professorUser")).thenReturn(professor);
        when(notificationsService.getNotifications(professor)).thenReturn(List.of(new Notification()));
        mockMvc.perform(get("/professor/show-notifications"))
            .andExpect(status().isOk())
            .andExpect(view().name("professor/professor-notifications"))
            .andExpect(model().attributeExists("notifications"));
    }

}
