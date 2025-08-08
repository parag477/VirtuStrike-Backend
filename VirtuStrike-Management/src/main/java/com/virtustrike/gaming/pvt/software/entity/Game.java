package com.virtustrike.gaming.pvt.software.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Entity
@Data
@Table(name = "game")
public class Game implements Serializable {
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

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_at", updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt = new Date();

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl; // store as comma-separated values

    @Column(name = "video_url", columnDefinition = "TEXT")
    private String videoUrl;

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum GameStatus {
        ACTIVE, INACTIVE
    }

    public List<String> getImageUrlList() {
        return imageUrl != null ? List.of(imageUrl.split(",")) : List.of();
    }

    public void setImageUrlList(List<String> urls) {
        this.imageUrl = String.join(",", urls);
    }

    public List<String> getVideoUrlList() {
        return videoUrl != null ? List.of(videoUrl.split(",")) : List.of();
    }

    public void setVideoUrlList(List<String> urls) {
        this.videoUrl = String.join(",", urls);
    }
}