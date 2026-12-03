package myy803.traineeshipmanagement.mappers;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import myy803.traineeshipmanagement.domain.Notification;
import myy803.traineeshipmanagement.domain.User;

public interface NotificationMapper extends JpaRepository<Notification,Integer> {

	 List<Notification> findByReceiver(User receiver);
	
}