package org.yashraj.campusconnect.model;


import jakarta.persistence.*;

@Entity
@Table(name = "REQUEST_CHAT")
public class RequestChat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
