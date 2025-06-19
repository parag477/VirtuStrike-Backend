package com.virtustrike.gaming.pvt.software.entity;

import java.io.Serializable;
import jakarta.persistence.*;
import java.util.List;

/**
 * The persistent class for the city database table.
 * 
 */
@Entity
@NamedQuery(name = "City.findAll", query = "SELECT c FROM City c")
public class City implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private int id;

	private String name;

	// bi-directional many-to-one association to Addres
	@OneToMany(mappedBy = "city")
	private List<Addres> addreses;

	// bi-directional many-to-one association to Center
	@OneToMany(mappedBy = "city")
	private List<Center> centers;

	// bi-directional many-to-one association to State
	@ManyToOne
	private State state;

	public City() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public List<Addres> getAddreses() {
		return this.addreses;
	}

	public void setAddreses(List<Addres> addreses) {
		this.addreses = addreses;
	}

	public Addres addAddres(Addres addres) {
		getAddreses().add(addres);
		addres.setCity(this);

		return addres;
	}

	public Addres removeAddres(Addres addres) {
		getAddreses().remove(addres);
		addres.setCity(null);

		return addres;
	}

	public List<Center> getCenters() {
		return this.centers;
	}

	public void setCenters(List<Center> centers) {
		this.centers = centers;
	}

	public Center addCenter(Center center) {
		getCenters().add(center);
		center.setCity(this);

		return center;
	}

	public Center removeCenter(Center center) {
		getCenters().remove(center);
		center.setCity(null);

		return center;
	}

	public State getState() {
		return this.state;
	}

	public void setState(State state) {
		this.state = state;
	}
}