package myy803.traineeshipmanagement.domain;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "Professor")
public class Professor extends User {

	private static final long serialVersionUID = 1L;
	@Column(name = "professorName", length = 100)
	private String professorName;
    @Column(name = "professorInterests", length = 100)
	private String professorInterests;
    @OneToMany(mappedBy = "supervisor", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<TraineeshipPosition> supervisedPositions;
	
	public Professor(String theProfessorName, String theProfessorInterests) {
		this.professorName = theProfessorName;
		this.professorInterests = theProfessorInterests;
		this.supervisedPositions = new ArrayList<>();
	}

	public Professor() {
		this.supervisedPositions = new ArrayList<>();
	}
	
	public String getProfessorName() {
		return this.professorName;
	}
	
	public void setProfessorName(String newProfessorName) {
		this.professorName = newProfessorName;
	}
	
	public String getProfessorInterests() {
		return this.professorInterests;
	}
	
	public void setProfessorInterests(String newProfessorInterests) {
		this.professorInterests = newProfessorInterests;
	}
	
	public List<TraineeshipPosition> getSupervisedPositions() {
		return this.supervisedPositions;
	}
	
	public void setSupervisedPositions(List<TraineeshipPosition> newSupervisedPositions) {
		this.supervisedPositions = newSupervisedPositions;
	}
	
	public void addSupervisedPosition(TraineeshipPosition position) {
		this.supervisedPositions.add(position);
	}
	
}