package myy803.traineeshipmanagement.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import myy803.traineeshipmanagement.domain.Company;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.mappers.CompanyMapper;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;

@Service
public class CompanyServiceImpl implements CompanyService {

	@Autowired
	private BCryptPasswordEncoder bCryptPasswordEncoder;
	
	@Autowired
	private CompanyMapper companyMapper;
	
	@Autowired
	private TraineeshipPositionMapper traineeshipPositionMapper;
	
	@Override
	public Company retrieveProfile(String username) {
		Optional<Company> company = companyMapper.findByUsername(username);
		return company.get();
	}

	@Override
	public void saveProfile(Company company) {
	    String rawPassword = company.getPassword();
	    if (!rawPassword.startsWith("$2a$") && !rawPassword.startsWith("$2b$")) {
	        String encodedPassword = bCryptPasswordEncoder.encode(rawPassword);
	        company.setPassword(encodedPassword);
	    }
	    companyMapper.save(company);
	}
	
	@Override
	public boolean usernameExists(String username) {
		Optional<Company> storedCompany = companyMapper.findByUsername(username);
		return storedCompany.isPresent();
	}

	@Override
	public void createNewPosition(TraineeshipPosition position) {
		traineeshipPositionMapper.save(position);
	}

	@Override
	public List<TraineeshipPosition> retrieveOfferedPositions(Company company) {
		List<TraineeshipPosition> offeredPositions = traineeshipPositionMapper.findByCompanyAndIsAssigned(company,false);
		return offeredPositions;
	}

	@Override
	public List<TraineeshipPosition> retrieveAssignedPositions(Company company) {
		List<TraineeshipPosition> positions = traineeshipPositionMapper.findByCompanyAndIsAssigned(company,true);
		List<TraineeshipPosition> assignedPositions = new ArrayList<>();
		for (TraineeshipPosition position:positions) {
			if (!position.getIsCompleted()) assignedPositions.add(position);
		}
		return assignedPositions;
	} 
	
	@Override
	public TraineeshipPosition retrievePositionById(int positionId) {
		return traineeshipPositionMapper.findById(positionId).get();
	}
	
	@Override
	public void deletePosition(TraineeshipPosition position) {
		traineeshipPositionMapper.delete(position);
	}
	
	@Override
	public void evaluateStudent(TraineeshipPosition position, int motivation, int effectiveness, int efficiency) {
		StudentEvaluation evaluation = new StudentEvaluation(motivation,effectiveness,efficiency);
		position.addStudentEvaluation(evaluation);
		evaluation.setTraineeshipPosition(position);
		traineeshipPositionMapper.save(position);
	}

}