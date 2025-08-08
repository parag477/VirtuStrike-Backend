package com.virtustrike.gaming.pvt.software.entity;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The persistent class for the addreses database table.
 * 
 */
@Entity
@Table(name = "addreses")
@NamedQuery(name = "Addres.findAll", query = "SELECT a FROM Addres a")
public class Addres implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private int id;

	@Column(name = "near_by")
	private String nearBy;

	private int pincode;

	private String place;

	// bi-directional many-to-one association to City
	@ManyToOne
	private City city;

	public Addres() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNearBy() {
		return this.nearBy;
	}

	public void setNearBy(String nearBy) {
		this.nearBy = nearBy;
	}

	public int getPincode() {
		return this.pincode;
	}

	public void setPincode(int pincode) {
		this.pincode = pincode;
	}

	public String getPlace() {
		return this.place;
	}

	public void setPlace(String place) {
		this.place = place;
	}

	public City getCity() {
		return this.city;
	}

	public void setCity(City city) {
		this.city = city;
	}
}