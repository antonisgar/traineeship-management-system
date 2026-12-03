package myy803.traineeshipmanagement.domain;

public enum Role {
	STUDENT("Student"),
	PROFESSOR("Professor"),
	COMPANY("Company"),
	COMMITTEE("Committee");
	
	private final String value;
	
	private Role(String theValue) {
		this.value = theValue;
	}
	
	public String getValue() {
		return this.value;
	}
}