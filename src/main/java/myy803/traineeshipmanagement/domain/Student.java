package myy803.traineeshipmanagement.domain;


import jakarta.persistence.*;

@Entity
@Table(name = "Student")
public class Student extends User {

	private static final long serialVersionUID = 1L;
	@Column(name = "studentName", length = 100)
	private String studentName;
    @Column(name = "AM", unique = true, length = 20)
	private String AM;
    @Column(name = "avgGrade")
	private double avgGrade;
    @Column(name = "preferredLocation", length = 100)
	private String preferedLocation;
    @Column(name = "studentInterests", length = 100)
	private String studentInterests;
    @Column(name = "skills", length = 100)
	private String skills;
    @Column(name = "lookingForTraineeship")
	private boolean lookingForTraineeship;
    @OneToOne
    @JoinColumn(name = "assignedPositionId", unique = true)
	private TraineeshipPosition assignedTraineeship;
	
	public Student(String theStudentName, String theAM, double theAvgGrade,
			String thePreferedLocation, String theStudentInterests, String theSkills,
			boolean theLookingForTraineeship) {
		this.studentName = theStudentName;
		this.AM = theAM;
		this.avgGrade = theAvgGrade;
		this.preferedLocation = thePreferedLocation;
		this.studentInterests = theStudentInterests;
		this.skills = theSkills;
		this.lookingForTraineeship = theLookingForTraineeship;
	}
	
	public Student() {}

	public String getStudentName() {
		return this.studentName;
	}
	
	public void setStudentName(String newStudentName) {
		this.studentName = newStudentName;
	}
	
	public String getAM() {
		return this.AM;
	}
	
	public void setAM(String newAM) {
		this.AM = newAM;
	}
	
	public double getAvgGrade() {
		return this.avgGrade;
	}
	
	public void setAvgGrade(double newAvgGrade) {
		this.avgGrade = newAvgGrade;
	}
	
	public String getPreferedLocation() {
		return this.preferedLocation;
	}
	
	public void setPreferedLocation(String newPreferedLocation) {
		this.preferedLocation = newPreferedLocation;
	}
	
	public String getStudentInterests() {
		return this.studentInterests;
	}
	
	public void setStudentInterests(String newStudentInterests) {
		this.studentInterests = newStudentInterests;
	}
	
	public String getSkills() {
		return this.skills;
	}
	
	public void setSkills(String newSkills) {
		this.skills = newSkills;
	}
	
	public boolean getLookingForTraineeship() {
		return this.lookingForTraineeship;
	}
	
	public void setLookingForTraineeship(boolean newLookingForTraineeship) {
		this.lookingForTraineeship = newLookingForTraineeship;
	}
	
	public TraineeshipPosition getAssignedTraineeship() {
		return this.assignedTraineeship;
	}
	
	public void setAssignedTraineeship(TraineeshipPosition newAssignedTraineeship) {
		this.assignedTraineeship = newAssignedTraineeship;
	}
	
	public void assingTraineeship(TraineeshipPosition position) {
		this.assignedTraineeship = position;
	}
	
	public void addLogbookReport(LogbookReport report) {
		this.assignedTraineeship.addLogbookReport(report);
	}
	
}