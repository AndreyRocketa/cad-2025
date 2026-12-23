package com.example.lab4;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "login_history")
public class LoginHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant loggedInAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(nullable = false, length = 45)
    private String ipAddress;

    protected LoginHistory() { }

    public LoginHistory(Instant loggedInAt, AppUser user, String ipAddress) {
        this.loggedInAt = loggedInAt;
        this.user = user;
        this.ipAddress = ipAddress;
    }

    public Long getId() { return id; }
    public Instant getLoggedInAt() { return loggedInAt; }
    public AppUser getUser() { return user; }
    public String getIpAddress() { return ipAddress; }
}
