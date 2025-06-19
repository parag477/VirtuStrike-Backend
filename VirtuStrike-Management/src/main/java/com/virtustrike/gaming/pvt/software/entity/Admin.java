package com.virtustrike.gaming.pvt.software.entity;

import java.io.Serializable;
import jakarta.persistence.*;
import lombok.Data;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Data;
import java.util.List;

/**
 * The persistent class for the admin database table.
 * 
 */
@Entity
@Data
@NamedQuery(name = "Admin.findAll", query = "SELECT a FROM Admin a")
public class Admin implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private int id;

	@NotBlank(message = "Email is required")
	@Email(message = "Invalid email format")
	private String email;

	@Column(name = "full_name")
	private String fullName;

	@NotBlank(message = "Mobile number is required")
	@Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be exactly 10 digits")
	@Column(name = "mobile_number")
	private String mobileNumber;

	@NotBlank(message = "Password is required")
	@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*#?&]).{8,}$", message = "Password must contain upper, lower, digit, and special character, and be at least 8 characters long")
	private String password;
}