package myy803.traineeshipmanagement.strategies;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PositionsSearchFactory {

	@Autowired
	private SearchBasedOnInterests searchBasedOnInterests;
	
	@Autowired
	private SearchBasedOnLocation searchBasedOnLocation;
	
	@Autowired
	private SearchBasedOnInterestsAndLocation searchBasedOnInterestsAndLocation;
	
	@Autowired
	private SearchWithoutStrategy searchWithoutStrategy;
	
	public PositionsSearchStrategy create(String strategy) {
		if (strategy.equals("interests")) {
			return searchBasedOnInterests;
		}
		else if (strategy.equals("location")) {
			return searchBasedOnLocation;
		}
		else if (strategy.equals("composite")) {
			return searchBasedOnInterestsAndLocation;
		}
		else {
			return searchWithoutStrategy;
		}
	}
	
	
}