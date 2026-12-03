package myy803.traineeshipmanagement.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import myy803.traineeshipmanagement.domain.CompanyEvaluation;
import myy803.traineeshipmanagement.domain.Professor;
import myy803.traineeshipmanagement.domain.StudentEvaluation;
import myy803.traineeshipmanagement.domain.TraineeshipPosition;
import myy803.traineeshipmanagement.mappers.ProfessorMapper;
import myy803.traineeshipmanagement.mappers.TraineeshipPositionMapper;

@Service
public class ProfessorServiceImpl implements ProfessorService {

	@Autowired
	private BCryptPasswordEncoder bCryptPasswordEncoder;
	
	@Autowired
	private ProfessorMapper professorMapper;
	
	@Autowired
	private TraineeshipPositionMapper traineeshipPositionMapper;
	
	@Override
	public Professor retrieveProfile(String username) {
		Optional<Professor> professor = professorMapper.findByUsername(username);
		return professor.get();
	}

	@Override
	public void saveProfile(Professor professor) {
	    String rawPassword = professor.getPassword();
	    if (!rawPassword.startsWith("$2a$") && !rawPassword.startsWith("$2b$")) {
	        String encodedPassword = bCryptPasswordEncoder.encode(rawPassword);
	        professor.setPassword(encodedPassword);
	    }
	    professorMapper.save(professor);
	}
	
	@Override
	public boolean usernameExists(String username) {
		Optional<Professor> storedProfessor = professorMapper.findByUsername(username);
		return storedProfessor.isPresent();
	}

	@Override
	public List<TraineeshipPosition> retrieveSupervisedPositions(Professor professor) {
		List<TraineeshipPosition> positions = traineeshipPositionMapper.findBySupervisor(professor);
		List<TraineeshipPosition> supervisedPositions = new ArrayList<>();
		for (TraineeshipPosition position:positions) {
			if (!position.getIsCompleted()) {
				supervisedPositions.add(position);
			}
		}
		return supervisedPositions;
	}

	@Override
	public void evaluateStudent(TraineeshipPosition position, int motivation, int effectiveness, int efficiency) {
		StudentEvaluation evaluation = new StudentEvaluation(motivation,effectiveness,efficiency);
		position.addStudentEvaluation(evaluation);
		evaluation.setTraineeshipPosition(position);
		traineeshipPositionMapper.save(position);
	}

	@Override
	public void evaluateCompany(TraineeshipPosition position, int facilities, int guidance) {
		CompanyEvaluation evaluation = new CompanyEvaluation(facilities,guidance);
		position.addCompanyEvaluation(evaluation);
		evaluation.setTraineeshipPosition(position);
		traineeshipPositionMapper.save(position);
	}
	
	@Override
	public TraineeshipPosition retrievePositionById(int positionId) {
		return traineeshipPositionMapper.findById(positionId).get();
	}

}