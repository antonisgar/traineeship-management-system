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
import myy803.traineeshipmanagement.controllers.CommitteeController;
import myy803.traineeshipmanagement.domain.Committee;
import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.CompanyEvaluation;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.Student;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.services.CommitteeService;
import myy803.traineeshipmanagement.services.NotificationsService;

@WebMvcTest(CommitteeController.class)
@ContextConfiguration(classes = TraineeshipmanagementApplication.class)
@AutoConfigureMockMvc(addFilters = false)
class CommitteeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CommitteeService committeeService;

    @MockBean
    private NotificationsService notificationsService;

    @BeforeEach
    void setupSecurityContext() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("testCommittee");

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testCommitteeHome() throws Exception {
        Committee committee = new Committee();
        committee.setUsername("testCommittee");
        when(committeeService.retrieveProfile("testCommittee")).thenReturn(committee);
        mockMvc.perform(get("/committee/committee-home"))
            .andExpect(status().isOk())
            .andExpect(view().name("committee/committee-home"))
            .andExpect(model().attributeExists("committee"))
            .andExpect(model().attribute("committee", committee));
    }
    
    @Test
    void testGoToUpdateProfile() throws Exception {
        Committee committee = new Committee();
        committee.setUsername("testCommittee");
        when(committeeService.retrieveProfile("testCommittee")).thenReturn(committee);
        mockMvc.perform(get("/committee/go-to-update-profile"))
            .andExpect(status().isOk())
            .andExpect(view().name("/committee/committee-update-profile"))
            .andExpect(model().attributeExists("committee"))
            .andExpect(model().attribute("committee", committee));
    }
    
    @Test
    void testUpdateProfile() throws Exception {
        Committee dbCommittee = new Committee();
        dbCommittee.setUsername("testCommittee");
        when(committeeService.retrieveProfile("testCommittee")).thenReturn(dbCommittee);
        Committee formCommittee = new Committee();
        formCommittee.setCommitteeName("Test Committee Name");
        mockMvc.perform(post("/committee/update-profile")
                .flashAttr("committee", formCommittee))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/committee/committee-home"));
        verify(committeeService).saveProfile(any(Committee.class));
    }

    @Test
    void testApplicantStudents() throws Exception {
        Student student = new Student();
        when(committeeService.retrieveApplicantStudents()).thenReturn(List.of(student));
        mockMvc.perform(get("/committee/applicant-students"))
            .andExpect(status().isOk())
            .andExpect(view().name("/committee/committee-student-applications"))
            .andExpect(model().attributeExists("students"));
    }
    
    @Test
    void testInProgressApplications() throws Exception {
        when(committeeService.retrieveInProgressApplications()).thenReturn(List.of(new TraineeshipPosition()));
        mockMvc.perform(get("/committee/in-progress-applications"))
            .andExpect(status().isOk())
            .andExpect(view().name("/committee/committee-in-progress-applications"))
            .andExpect(model().attributeExists("positions"));
    }

    @Test
    void testRunningPositions() throws Exception {
        when(committeeService.retrieveRunningPositions()).thenReturn(List.of(new TraineeshipPosition()));
        mockMvc.perform(get("/committee/running-positions"))
            .andExpect(status().isOk())
            .andExpect(view().name("/committee/committee-running-positions"))
            .andExpect(model().attributeExists("positions"));
    }

    @Test
    void testCompletedPositions() throws Exception {
        when(committeeService.retrieveCompletedPositions()).thenReturn(List.of(new TraineeshipPosition()));
        mockMvc.perform(get("/committee/completed-positions"))
            .andExpect(status().isOk())
            .andExpect(view().name("/committee/committee-completed-positions"))
            .andExpect(model().attributeExists("positions"));
    }
    
    @Test
    void testShowStudentDetails() throws Exception {
        Student student = new Student();
        student.setStudentName("Test Name");
        when(committeeService.retrieveStudentById("Test Username")).thenReturn(student);
        mockMvc.perform(get("/committee/show-student-details")
                .param("student_id", "Test Username"))
            .andExpect(status().isOk())
            .andExpect(view().name("committee/committee-student-details"))
            .andExpect(model().attributeExists("student"))
            .andExpect(model().attribute("student", student));
    }
    
    @Test
    void testShowPositionDetails_ReturnsPositionView() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        Company company = new Company();
        company.setCompanyName("Test Name");
        position.setCompany(company);
        when(committeeService.retrievePositionById(1)).thenReturn(position);
        mockMvc.perform(get("/committee/show-position-details")
                .param("position_id", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("/committee/committee-position-details"))
            .andExpect(model().attributeExists("position"))
            .andExpect(model().attribute("position", position));
    }

    @Test
    void testShowAvailablePositions() throws Exception {
        Student student = new Student();
        when(committeeService.retrieveStudentById("Test Username")).thenReturn(student);
        when(committeeService.retrieveAvailablePositions("Test Username", "default")).thenReturn(List.of(new TraineeshipPosition()));
        mockMvc.perform(get("/committee/show-positions")
                .param("student_id", "Test Username")
                .param("strategy", "default"))
            .andExpect(status().isOk())
            .andExpect(view().name("/committee/committee-assign-position"))
            .andExpect(model().attributeExists("positions"))
            .andExpect(model().attributeExists("student"));
    }

    @Test
    void testAssignPosition() throws Exception {
        mockMvc.perform(get("/committee/assign-position")
                .param("position_id", "1")
                .param("student_id", "Test Username"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/committee/committee-home"));
        verify(committeeService).assignPosition(1, "Test Username");
        verify(notificationsService).sendNotificationsForPositionAssignment(1);
    }
    
    @Test
    void testShowSupervisors() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        Student student = new Student();
        student.setStudentName("Test Student");
        position.setStudent(student);
        Professor professor = new Professor();
        when(committeeService.retrievePositionById(1)).thenReturn(position);
        when(committeeService.retrieveMatchingProfessors(1, "default")).thenReturn(List.of(professor));
        mockMvc.perform(get("/committee/show-supervisors")
                .param("position_id", "1")
                .param("strategy", "default"))
            .andExpect(status().isOk())
            .andExpect(view().name("/committee/committee-assign-professor"))
            .andExpect(model().attributeExists("professors"))
            .andExpect(model().attributeExists("position"))
            .andExpect(model().attribute("position", position));
    }

    @Test
    void testAssignSupervisor() throws Exception {
        mockMvc.perform(get("/committee/assign-supervisor")
                .param("position_id", "1")
                .param("professor_id", "Test Professor"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/committee/committee-home"));
        verify(committeeService).assignSupervisor(1, "Test Professor");
        verify(notificationsService).sendNotificationsForSupervisorAssignment(1);
    }

    @Test
    void testShowSupervisorDetails() throws Exception {
        Professor prof = new Professor();
        prof.setProfessorName("Dr. Test Professor");
        when(committeeService.retrieveProfessorById("Test Professor")).thenReturn(prof);
        mockMvc.perform(get("/committee/show-supervisor-details")
                .param("professor_id", "Test Professor"))
            .andExpect(status().isOk())
            .andExpect(view().name("committee/committee-professor-details"))
            .andExpect(model().attributeExists("professor"));
    }
    
    @Test
    void testShowCompanyDetails() throws Exception {
        Company company = new Company();
        company.setCompanyName("Test Company");
        TraineeshipPosition position = new TraineeshipPosition();
        position.setCompany(company);
        when(committeeService.retrievePositionById(1)).thenReturn(position);
        mockMvc.perform(get("/committee/show-company-details")
                .param("position_id", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("committee/committee-company-details"))
            .andExpect(model().attributeExists("company"));
    }

    @Test
    void testShowStudentEvaluations() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        Student student = new Student();
        student.setStudentName("Test Student");
        position.setStudent(student);
        when(committeeService.retrievePositionById(1)).thenReturn(position);
        when(committeeService.retrieveStudentEvaluations(position))
            .thenReturn(List.of(new StudentEvaluation()));
        mockMvc.perform(get("/committee/show-student-evaluations")
                .param("position_id", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("/committee/committee-student-evaluations"))
            .andExpect(model().attributeExists("position"))
            .andExpect(model().attributeExists("evaluations"));
    }
    
    @Test
    void testShowCompanyEvaluations() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        Company company = new Company();
        company.setCompanyName("Test Company");
        position.setCompany(company);
        when(committeeService.retrievePositionById(1)).thenReturn(position);
        when(committeeService.retrieveCompanyEvaluations(position))
            .thenReturn(List.of(new CompanyEvaluation()));
        mockMvc.perform(get("/committee/show-company-evaluations")
                .param("position_id", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("/committee/committee-company-evaluations"))
            .andExpect(model().attributeExists("position"))
            .andExpect(model().attributeExists("evaluations"));
    }

    @Test
    void testGoToAssignGrade() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        when(committeeService.retrievePositionById(1)).thenReturn(position);
        mockMvc.perform(get("/committee/go-to-assign-grade")
                .param("position_id", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("committee/committee-assign-grade"))
            .andExpect(model().attributeExists("position"));
    }

    @Test
    void testAssignGrade() throws Exception {
        TraineeshipPosition position = new TraineeshipPosition();
        when(committeeService.retrievePositionById(1)).thenReturn(position);
        mockMvc.perform(post("/committee/assign-grade")
                .param("position_id", "1")
                .param("pass", "true"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/committee/committee-home"));
        verify(committeeService).gradePosition(position, true);
        verify(notificationsService).sendNotificationsForPositionEnd(1);
    }

}
