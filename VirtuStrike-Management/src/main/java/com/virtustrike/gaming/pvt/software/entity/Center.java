package com.virtustrike.gaming.pvt.software.entity;

import java.io.Serializable;
import jakarta.persistence.*;
import lombok.Data;

/**
 * The persistent class for the center database table.
 * 
 */
@Entity
@Data
@NamedQuery(name = "Center.findAll", query = "SELECT c FROM Center c")
public class Center implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private int id;

	@Lob
	private String address;

	@Column(name = "center_name")
	private String centerName;

	@Column(name = "near_by")
	private String nearBy;

	private int pincode;

	// bi-directional many-to-one association to Admin
	@ManyToOne
	private Admin admin;

	// bi-directional many-to-one association to City
	@ManyToOne
	private City city;
}