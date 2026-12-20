package com.szewczus.portfolio.about;

import jakarta.persistence.*;

@Entity
@Table(name = "about")
public class About {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @Column(nullable = false)
    private String content_pl;
    @Column(nullable = false)
    private String content_en;

    public About(Long id, String content_pl, String content_en) {
        this.id = id;
        this.content_pl = content_pl;
        this.content_en = content_en;
    }

    public About() {
    }

    public Long getId() {
        return id;
    }

    public String getContent_pl() {
        return content_pl;
    }

    public String getContent_en() {
        return content_en;
    }
}
