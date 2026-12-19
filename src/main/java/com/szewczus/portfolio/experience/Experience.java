package com.szewczus.portfolio.experience;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import org.hibernate.annotations.EmbeddedColumnNaming;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "experience")
public class Experience {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String companyName;

    @EmbeddedColumnNaming("position_%s")
    private LocalizedText position;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    @EmbeddedColumnNaming("project_description_%s")
    private LocalizedText projectDescription;

    @OneToMany(mappedBy = "experience", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ExperienceItem> items = new ArrayList<>();

    protected Experience() {
        // required by JPA
    }

    public Experience(String companyName, LocalizedText position, LocalDate startDate, LocalDate endDate,
                      LocalizedText projectDescription) {
        this.companyName = companyName;
        this.position = position;
        this.startDate = startDate;
        this.endDate = endDate;
        this.projectDescription = projectDescription;
    }

    public void addItem(LocalizedText item) {
        items.add(new ExperienceItem(this, item));
    }

    public Long getId() {
        return id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public LocalizedText getPosition() {
        return position;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalizedText getProjectDescription() {
        return projectDescription;
    }

    public List<ExperienceItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
