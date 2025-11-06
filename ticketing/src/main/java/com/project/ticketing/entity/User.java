package com.project.ticketing.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

     //Relationships
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    private List<Ticket> ownedTickets;

    @OneToMany(mappedBy = "assignee", cascade = CascadeType.ALL)
    private List<Ticket> assignedTickets;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL)
    private List<TicketComment> comments;

    @OneToMany(mappedBy = "rater", cascade = CascadeType.ALL)
    private List<Rating> ratings;
}
