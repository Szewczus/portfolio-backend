package com.szewczus.portfolio.skill;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "skills")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String content;

    private String icon;

    protected Skill() {
        // required by JPA
    }

    public Skill(String content, String icon) {
        this.content = content;
        this.icon = icon;
    }

    public Long getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public String getIcon() {
        return icon;
    }
}
