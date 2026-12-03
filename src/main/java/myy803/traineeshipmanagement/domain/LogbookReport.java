package myy803.traineeshipmanagement.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "Logbookreport")
public class LogbookReport {

	@Id
	@Column(name = "id")
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private int id;
	@Column(name = "date", length = 100)
	private String date;
	@Column(name = "text", length = 100)
	private String text;
    @ManyToOne
    @JoinColumn(name = "traineeshipPositionId")
	private TraineeshipPosition traineeshipPosition;
	
	public LogbookReport(String theDate, String theText) {
		this.date = theDate;
		this.text = theText;
	}
	
	public LogbookReport() {}
	
	public int getId() {
		return this.id;
	}
	
	public void setId(int newId) {
		this.id = newId;
	}
	
	public String getDate() {
		return this.date;
	}
	
	public void setDate(String newDate) {
		this.date = newDate;
	}
	
	public String getText() {
		return this.text;
	}
	
	public void setText(String newText) {
		this.text = newText;
	}
	
	public TraineeshipPosition getTraineeshipPosition() {
		return this.traineeshipPosition;
	}
	
	public void setTraineeshipPosition(TraineeshipPosition newTraineeshipPosition) {
		this.traineeshipPosition = newTraineeshipPosition;
	}
}