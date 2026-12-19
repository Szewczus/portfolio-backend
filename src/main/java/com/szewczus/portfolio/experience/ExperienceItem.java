package com.szewczus.portfolio.experience;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.EmbeddedColumnNaming;

@Entity
@Table(name = "experience_item")
public class ExperienceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "experience_id", nullable = false)
    private Experience experience;

    @EmbeddedColumnNaming("item_%s")
    private LocalizedText item;

    protected ExperienceItem() {
        // required by JPA
    }

    ExperienceItem(Experience experience, LocalizedText item) {
        this.experience = experience;
        this.item = item;
    }

    public LocalizedText getItem() {
        return item;
    }
}
