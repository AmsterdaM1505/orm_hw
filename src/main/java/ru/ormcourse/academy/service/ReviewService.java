package ru.ormcourse.academy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.academy.dto.CatalogData.ReviewInput;
import ru.ormcourse.academy.dto.CatalogData.ReviewView;
import ru.ormcourse.academy.entity.CourseReview;
import ru.ormcourse.academy.repository.CourseReviewRepository;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReviewService {
    private final CourseReviewRepository reviews;
    private final PlatformAccess access;

    ReviewService(CourseReviewRepository reviews, PlatformAccess access) {
        this.reviews = reviews;
        this.access = access;
    }

    public List<ReviewView> list(long courseId) {
        access.course(courseId);
        return reviews.findAllByCourseIdOrderByIdAsc(courseId).stream().map(ReviewService::view).toList();
    }

    public ReviewView get(long courseId, long studentId) {
        return view(review(courseId, studentId));
    }

    @Transactional
    public ReviewView create(long courseId, long studentId, ReviewInput input) {
        var course = access.course(courseId);
        var student = access.enrolledStudent(course, studentId);
        if (reviews.findByCourseIdAndStudentId(courseId, studentId).isPresent()) {
            throw PlatformException.conflict("Студент уже оставил отзыв о курсе.");
        }
        return view(reviews.save(new CourseReview(course, student, input.rating(), input.comment(), Instant.now())));
    }

    @Transactional
    public ReviewView update(long courseId, long studentId, ReviewInput input) {
        CourseReview review = review(courseId, studentId);
        review.update(input.rating(), input.comment());
        return view(review);
    }

    @Transactional
    public void delete(long courseId, long studentId) {
        reviews.delete(review(courseId, studentId));
    }

    private CourseReview review(long courseId, long studentId) {
        return reviews.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> PlatformException.notFound("Отзыв студента", studentId));
    }

    private static ReviewView view(CourseReview review) {
        return new ReviewView(review.getId(), review.getCourse().getId(), review.getStudent().getId(),
                review.getRating(), review.getComment(), review.getCreatedAt());
    }
}
