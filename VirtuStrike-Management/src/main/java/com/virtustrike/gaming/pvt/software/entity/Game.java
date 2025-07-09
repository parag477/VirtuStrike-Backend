package com.virtustrike.gaming.pvt.software.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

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

	@Column(columnDefinition = "TEXT")
	private String story;

	@Column(name = "max_players", nullable = false)
	private int maxPlayers;
	@Column(name = "min_players", nullable = false)
	private int minPlayers;

	@ManyToOne
	@JoinColumn(name = "center_id")
	private Center center;

	@Enumerated(EnumType.STRING)
	private GameStatus status = GameStatus.ACTIVE;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	@Column(name = "created_at", updatable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date createdAt = new Date();

	@Column(name = "image_url", columnDefinition = "TEXT")
	private String imageUrl;
	
	@Column(name = "video_url", columnDefinition = "TEXT")
	private String videoUrl;

	// @Column(name = "image_urls", columnDefinition = "TEXT")
	// private List<String> imageUrl; // Store comma-separated paths

	public enum GameStatus {
		ACTIVE, INACTIVE
	}
}