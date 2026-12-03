package myy803.traineeshipmanagement.domain;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "company")
public class Company extends User {

	private static final long serialVersionUID = 1L;
	@Column(name = "company_name", length = 100)
	private String companyName;
	@Column(name = "company_location", length = 100)
	private String companyLocation;
	@OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<TraineeshipPosition> positions;
	
	public Company(String theCompanyName, String theCompanyLocation) {
		this.companyName = theCompanyName;
		this.companyLocation = theCompanyLocation;
		this.positions = new ArrayList<>();
	}

	public Company() {
		this.positions = new ArrayList<>();
	}

	public String getCompanyName() {
		return this.companyName;
	}
	
	public void setCompanyName(String newCompanyName) {
		this.companyName = newCompanyName;
	}
	
	public String getCompanyLocation() {
		return this.companyLocation;
	}
	
	public void setCompanyLocation(String newCompanyLocation) {
		this.companyLocation = newCompanyLocation;
	}
	
	public List<TraineeshipPosition> getPositions() {
		return this.positions;
	}
	
	public void addPosition(TraineeshipPosition position) {
		this.positions.add(position);
	}
	
}