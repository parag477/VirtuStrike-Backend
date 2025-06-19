package com.virtustrike.gaming.pvt.software.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

import java.util.Date;
import java.util.List;

@Entity
@Data
@Table(name = "game")
public class Game implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	private String name;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Column(name = "price_per_hour", nullable = false)
	private BigDecimal pricePerHour;

	@Column(name = "max_players", nullable = false)
	private int maxPlayers;

	@ManyToOne
	@JoinColumn(name = "center_id")
	private Center center;

	@Enumerated(EnumType.STRING)
	private GameStatus status = GameStatus.ACTIVE;

	@Column(name = "created_at", updatable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date createdAt = new Date(); // this auto-sets the creation timestamp

	@Column(name = "image_url", columnDefinition = "TEXT")
	private String imageUrl; // Store as a comma-separated string or JSON array

//    @Column(name = "image_urls", columnDefinition = "TEXT")
//    private List<String> imageUrl; // Store comma-separated paths

	public enum GameStatus {
		ACTIVE, INACTIVE
	}
}