package com.owebuddy.model;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "expense_groups")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "user"})
public class Group {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;
    private String type; // e.g., "trip", "home", "event", "other"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "group_members",
        joinColumns = @JoinColumn(name = "group_id"),
        inverseJoinColumns = @JoinColumn(name = "friend_id")
    )
    private Set<Friend> members = new HashSet<>();

    public Group() {
    }

    public Group(String name, String description, String type, User user, Set<Friend> members) {
        this.name = name;
        this.description = description;
        this.type = type;
        this.user = user;
        this.members = new HashSet<>(members);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Set<Friend> getMembers() {
        return members;
    }

    public void setMembers(Set<Friend> members) {
        this.members = members;
    }
}
