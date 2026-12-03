package myy803.traineeshipmanagement.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "CompanyEvaluation")
public class CompanyEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "facilities")
	private int facilities;
	@Column(name = "guidance")
	private int guidance;
    @ManyToOne
    @JoinColumn(name = "traineeshipPositionId")
    private TraineeshipPosition traineeshipPosition;
	
	public CompanyEvaluation(int theFacilities, int theGuidance) {
		this.facilities = theFacilities;
		this.guidance = theGuidance;
	}
	
	public CompanyEvaluation() {}
	
	public int getId() {
		return this.id;
	}
	
	public int getFacilities() {
		return this.facilities;
	}
	
	public void setFacilities(int newFacilities) {
		this.facilities = newFacilities;
	}
	
	public int getGuidance() {
		return this.guidance;
	}
	
	public void setGuidance(int newGuidance) {
		this.guidance = newGuidance;
	}
	
	public TraineeshipPosition getTraineeshipPosition() {
		return this.traineeshipPosition;
	}
	
	public void setTraineeshipPosition(TraineeshipPosition newTraineeshipPosition) {
		this.traineeshipPosition = newTraineeshipPosition;
	}
	
}