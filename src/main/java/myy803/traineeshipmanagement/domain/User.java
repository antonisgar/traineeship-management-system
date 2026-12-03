package myy803.traineeshipmanagement.domain;

import java.util.Collection;
import java.util.Collections;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public class User implements UserDetails {

	private static final long serialVersionUID = 1L;
	@Id
	@Column(name = "username", length = 50)
	private String username;
	@Column(name = "password", length = 100)
	private String password;
	@Enumerated(EnumType.STRING)
	@Column(name = "role")
	private Role role;

	public User() {}
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		 SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role.name());
	     return Collections.singletonList(authority);
	}

	@Override
	public String getUsername() {
		return this.username;
	}
	
	public void setUsername(String newUsername) {
		this.username = newUsername;
	}
	
	@Override
	public String getPassword() {
		return this.password;
	}
	
	public void setPassword(String newPassword) {
		this.password = newPassword;
	}
	
	public Role getRole() {
		return this.role;
	}
	
	public void setRole(Role newRole) {
		this.role = newRole;
	}
}
