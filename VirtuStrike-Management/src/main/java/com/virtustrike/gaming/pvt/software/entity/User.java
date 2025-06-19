package com.virtustrike.gaming.pvt.software.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "user")
@Data
@NamedQuery(name = "User.findAll", query = "SELECT u FROM User u")
public class User implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private int id;

	@Column(name = "full_name")
	private String fullName;

	private String email;

	@Column(name = "mobile_number")
	private String mobileNumber;

	private String gender;

	@Column(name = "date_of_birth")
	private LocalDate dateOfBirth;

	private String password;

	private int otp;

	@Column(name = "is_deleted")
	private byte isDeleted;

	@Column(name = "created_at")
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
	}
}