package myy803.traineeshipmanagement.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "TraineeshipPosition")
public class TraineeshipPosition {
    
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "title", length = 100)
	private String title;
	@Column(name = "description", length = 100)
	private String description;
	@Column(name = "fromDate", length = 100)
	private String fromDate;
	@Column(name = "toDate", length = 100)
	private String toDate;
	@Column(name = "topics", length = 100)
	private String topics;
	@Column(name = "skills", length = 100)
	private String skills;
	@Column(name = "isAssigned")
	private boolean isAssigned;
	@Column(name = "isCompleted")
	private boolean isCompleted;
	@OneToMany(mappedBy = "traineeshipPosition", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<LogbookReport> studentLogbook;
	@Column(name = "passFailGrade")
	private boolean passFailGrade;
    @ManyToOne
    @JoinColumn(name = "studentUsername")
	private Student student;
    @ManyToOne
    @JoinColumn(name = "supervisorUsername")
	private Professor supervisor;
    @ManyToOne
    @JoinColumn(name = "companyUsername")
	private Company company;
    @OneToMany(mappedBy = "traineeshipPosition", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<StudentEvaluation> studentEvaluations;
    @OneToMany(mappedBy = "traineeshipPosition", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<CompanyEvaluation> companyEvaluations;
	
	public TraineeshipPosition(String theTitle, String theDescription, String theFromDate,
			String theToDate, String theTopics, String theSkills, boolean theIsAssigned,
			boolean thePassFailGrade, Student theStudent, Professor theSupervisor,
			Company theCompany) {
		this.title = theTitle;
		this.description = theDescription;
		this.fromDate = theFromDate;
		this.toDate = theToDate;
		this.topics = theTopics;
		this.skills = theSkills;
		this.isAssigned = theIsAssigned;
		this.passFailGrade = thePassFailGrade;
		this.student = theStudent;
		this.supervisor = theSupervisor;
		this.company = theCompany;
		this.studentLogbook = new ArrayList<>();
		this.studentEvaluations = new ArrayList<>();
		this.companyEvaluations = new ArrayList<>();
	}
	
	public TraineeshipPosition() {}
	
	public int getId() {
		return this.id;
	}
	
	public void setId(int newId) {
		this.id = newId;
	}
	
	public String getTitle() {
		return this.title;
	}
	
	public void setTitle(String newTitle) {
		this.title = newTitle;
	}
	
	public String getDescription() {
		return this.description;
	}
	
	public void setDescription(String newDescription) {
		this.description = newDescription;
	}
	
	public String getFromDate() {
		return this.fromDate;
	}
	
	public void setFromDate(String newFromDate) {
		this.fromDate = newFromDate;
	}
	
	public String getToDate() {
		return this.toDate;
	}
	
	public void setToDate(String newToDate) {
		this.toDate = newToDate;
	}
	
	public String getTopics() {
		return this.topics;
	}
	
	public void setTopics(String newTopics) {
		this.topics = newTopics;
	}
	
	public String getSkills() {
		return this.skills;
	}
	
	public void setSkills(String newSkills) {
		this.skills = newSkills;
	}
	
	public boolean getIsAssigned() {
		return this.isAssigned;
	}
	
	public void setIsAssigned(boolean newIsAssigned) {
		this.isAssigned = newIsAssigned;
	}
	
	public List<LogbookReport> getStudentLogbook() {
		return this.studentLogbook;
	}
	
	public void setStudentLogbook(List<LogbookReport> newStudentLogbook) {
		this.studentLogbook = newStudentLogbook;
	}
	
	public void addLogbookReport(LogbookReport report) {
		this.studentLogbook.add(report);
	}
	
	public boolean getPassFailGrade() {
		return this.passFailGrade;
	}
	
	public void setPassFailGrade(boolean newPassFailGrade) {
		this.passFailGrade = newPassFailGrade;
	}
	
	public boolean getIsCompleted() {
		return this.isCompleted;
	}
	
	public void setIsCompleted(boolean newIsCompleted) {
		this.isCompleted = newIsCompleted;
	}
	
	public Student getStudent() {
		return this.student;
	}
	
	public void setStudent(Student newStudent) {
		this.student = newStudent;
	}
	
	public Professor getSupervisor() {
		return this.supervisor;
	}
	
	public void setSupervisor(Professor newSupervisor) {
		this.supervisor = newSupervisor;
	}
	
	public Company getCompany() {
		return this.company;
	}
	
	public void setCompany(Company newCompany) {
		this.company = newCompany;
	}
	
	public List<StudentEvaluation> getStudentEvaluations() {
		return this.studentEvaluations;
	}
	
	public void setStudentEvaluations(List<StudentEvaluation> newStudentEvaluations) {
		this.studentEvaluations = newStudentEvaluations;
	}
	
	public List<CompanyEvaluation> getCompanyEvaluations() {
		return this.companyEvaluations;
	}
	
	public void setCompanyEvaluations(List<CompanyEvaluation> newCompanyEvaluations) {
		this.companyEvaluations = newCompanyEvaluations;
	}
	
	public void addStudentEvaluation(StudentEvaluation evaluation) {
		this.studentEvaluations.add(evaluation);
	}
	
	public void addCompanyEvaluation(CompanyEvaluation evaluation) {
		this.companyEvaluations.add(evaluation);
	}
	
}