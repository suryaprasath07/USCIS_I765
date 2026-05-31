package org.example.model;

import jakarta.persistence.*;
import lombok.Data;
import org.example.model.enums.premiumInfoEnum;
import org.example.model.enums.status;
import org.example.model.enums.type;

import java.time.LocalDate;


@Data
@Entity
@Table(name = "reddit_posts")
public class RedditPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private LocalDate postDate;

    @Column(length = 5000, nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    private type applicationType;

    private LocalDate appliedDate;

    @Enumerated(EnumType.STRING)
    private status applicationStatus;

    private LocalDate finalDate;
    private LocalDate rfe;

    private LocalDate biometricsRequested;
    private LocalDate biometricsCompleted;

    private LocalDate applicationApproved;
    private LocalDate applicationReceived;

    @Enumerated(EnumType.STRING)
    private premiumInfoEnum premiumInfoEnum;

    private LocalDate premiumDate;
}