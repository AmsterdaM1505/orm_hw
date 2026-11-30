package ru.ormcourse.academy.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "assignments")
public class Assignment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 8000)
    private String description;

    @Column(nullable = false)
    private Instant dueAt;

    @Column(nullable = false)
    private int maxScore;

    @OneToMany(mappedBy = "assignment", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Submission> submissions = new ArrayList<>();

    protected Assignment() {
    }

    public Assignment(Lesson lesson, String title, String description, Instant dueAt, int maxScore) {
        this.lesson = lesson;
        this.title = title;
        this.description = description;
        this.dueAt = dueAt;
        this.maxScore = maxScore;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public List<Submission> getSubmissions() {
        return Collections.unmodifiableList(submissions);
    }

    public void update(String title, String description, Instant dueAt, int maxScore) {
        this.title = title;
        this.description = description;
        this.dueAt = dueAt;
        this.maxScore = maxScore;
    }
}
