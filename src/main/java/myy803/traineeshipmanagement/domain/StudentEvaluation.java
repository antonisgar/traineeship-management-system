package myy803.traineeshipmanagement.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "StudentEvaluation")
public class StudentEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "motivation")
	private int motivation;
	@Column(name = "effectiveness")
	private int effectiveness;
	@Column(name = "efficiency")
	private int efficiency;
    @ManyToOne
    @JoinColumn(name = "traineeshipPositionId")
    private TraineeshipPosition traineeshipPosition;
	
	public StudentEvaluation(int theMotivation, int theEffectiveness, int theEfficiency) {
		this.motivation = theMotivation;
		this.effectiveness = theEffectiveness;
		this.efficiency = theEfficiency;
	}
	
	public StudentEvaluation() {}
	
	public int getId() {
		return this.id;
	}
	
	public int getMotivation() {
		return this.motivation;
	}
	
	public void setMotivation(int newMotivation) {
		this.motivation = newMotivation;
	}
	
	public int getEffectiveness() {
		return this.effectiveness;
	}
	
	public void setEffectiveness(int newEffectiveness) {
		this.effectiveness = newEffectiveness;
	}

	public int getEfficiency() {
		return this.efficiency;
	}
	
	public void setEfficiency(int newEfficiency) {
		this.efficiency = newEfficiency;
	}
	
	public TraineeshipPosition getTraineeshipPosition() {
		return this.traineeshipPosition;
	}
	
	public void setTraineeshipPosition(TraineeshipPosition newTraineeshipPosition) {
		this.traineeshipPosition = newTraineeshipPosition;
	}
	
}