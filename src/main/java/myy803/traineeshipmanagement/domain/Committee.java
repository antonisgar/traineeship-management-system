package myy803.traineeshipmanagement.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "Committee")
public class Committee extends User {

	private static final long serialVersionUID = 1L;
	@Column(name = "committeeName", length = 100)
	private String committeeName;

	
	public Committee(String theCommitteeName) {
		this.committeeName = theCommitteeName;
	}

	public Committee() {}
	
	public String getCommitteeName() {
		return this.committeeName;
	}
	
	public void setCommitteeName(String newCommitteeName) {
		this.committeeName = newCommitteeName;
	}
	
}