package ru.ormcourse.academy.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "class_sessions")
public class ClassSession extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false)
    private Instant startsAt;

    @Column(nullable = false)
    private Instant endsAt;

    @Column(length = 2048)
    private String meetingUrl;

    protected ClassSession() {
    }

    public ClassSession(Course course, String title, Instant startsAt, Instant endsAt, String meetingUrl) {
        this.course = course;
        this.title = title;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.meetingUrl = meetingUrl;
    }

    public Course getCourse() {
        return course;
    }

    public String getTitle() {
        return title;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public String getMeetingUrl() {
        return meetingUrl;
    }

    public void update(String title, Instant startsAt, Instant endsAt, String meetingUrl) {
        this.title = title;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.meetingUrl = meetingUrl;
    }
}
