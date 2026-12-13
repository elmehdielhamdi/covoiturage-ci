package fr.univ.covoiturage.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "rating",
        uniqueConstraints = @UniqueConstraint(name = "uk_rating_trip_rater", columnNames = {"trip_id", "rater_id"})
)
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(optional = false)
    @JoinColumn(name = "rater_id", nullable = false)
    private UserAccount rater;

    @ManyToOne(optional = false)
    @JoinColumn(name = "rated_user_id", nullable = false)
    private UserAccount ratedUser;

    @Column(name = "score", nullable = false)
    private Integer score;

    @Column(name = "comment", length = 1000)
    private String comment;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public Trip getTrip() {
        return trip;
    }

    public void setTrip(Trip trip) {
        this.trip = trip;
    }

    public UserAccount getRater() {
        return rater;
    }

    public void setRater(UserAccount rater) {
        this.rater = rater;
    }

    public UserAccount getRatedUser() {
        return ratedUser;
    }

    public void setRatedUser(UserAccount ratedUser) {
        this.ratedUser = ratedUser;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
