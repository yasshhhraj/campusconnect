package org.yashraj.campusconnect.model;


import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "CONNECTION")
public class Connection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String user_id_a, user_id_b;


    private Status status;


    private LocalDateTime created_at;

    public Status getStatus() {
        return status;
    }

    public String getUser_id_a() {
        return user_id_a;
    }

    public void setUser_id_a(String user_id_a) {
        this.user_id_a = user_id_a;
    }

    public String getUser_id_b() {
        return user_id_b;
    }

    public void setUser_id_b(String user_id_b) {
        this.user_id_b = user_id_b;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public void setCreated_at(LocalDateTime created_at) {
        this.created_at = created_at;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
