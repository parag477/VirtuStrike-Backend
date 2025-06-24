package com.virtustrike.gaming.pvt.software.entity;

import java.io.Serializable;
import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Data;

/**
 * The persistent class for the contact_us database table.
 * 
 */
@Entity
@Data
@Table(name = "contact_us")
@NamedQuery(name = "ContactUs.findAll", query = "SELECT c FROM ContactUs c")
public class ContactUs implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private int id;


	@Lob
	private String description;

	private String email;

	@Column(name = "name")
	private String name;

	@Column(name = "mobile_number")
	private String mobileNumber;

	@Column(name = "subject")
	private String subject;
	 @Enumerated(EnumType.STRING)
	    @Column(nullable = true, columnDefinition = "enum('PENDING','RESOLVED','CLOSED') default 'PENDING'")
	    private Status status = Status.PENDING;



	    @Column(name = "submitted_on")
	    private LocalDate submittedOn;

	    @PrePersist
	    public void prePersist() {
	        if (submittedOn == null) {
	            submittedOn = LocalDate.now();
	        }
	    }
	    private String remark;

	    public enum Status {
	        PENDING,
	        RESOLVED,
	        CLOSED
	    }
	}