package myy803.traineeshipmanagement.mappers;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import myy803.traineeshipmanagement.domain.User;

public interface UserMapper extends JpaRepository<User,String> {

	Optional<User> findByUsername(String username);
	
}