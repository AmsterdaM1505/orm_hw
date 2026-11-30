package ru.ormcourse.academy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.academy.dto.CatalogData.CourseDetails;
import ru.ormcourse.academy.dto.CatalogData.CourseInput;
import ru.ormcourse.academy.dto.CatalogData.CourseView;
import ru.ormcourse.academy.dto.CatalogData.ModuleDetails;
import ru.ormcourse.academy.dto.CatalogData.Named;
import ru.ormcourse.academy.entity.Course;
import ru.ormcourse.academy.entity.Tag;
import ru.ormcourse.academy.repository.CategoryRepository;
import ru.ormcourse.academy.repository.CourseRepository;
import ru.ormcourse.academy.repository.TagRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import static ru.ormcourse.academy.service.PlatformAccess.require;

@Service
@Transactional(readOnly = true)
public class CourseService {
    private final CourseRepository courses;
    private final CategoryRepository categories;
    private final TagRepository tags;
    private final PlatformAccess access;

    CourseService(CourseRepository courses, CategoryRepository categories, TagRepository tags, PlatformAccess access) {
        this.courses = courses;
        this.categories = categories;
        this.tags = tags;
        this.access = access;
    }

    public List<CourseView> list() {
        return courses.findAllByOrderByIdAsc().stream().map(CourseService::view).toList();
    }

    public CourseDetails details(long id) {
        Course course = courses.findDetailsById(id)
                .orElseThrow(() -> PlatformException.notFound("Курс", id));
        List<ModuleDetails> modules = course.getModules().stream().map(module -> new ModuleDetails(
                ContentService.moduleView(module),
                module.getLessons().stream().map(ContentService::lessonView).toList())).toList();
        return new CourseDetails(view(course), modules);
    }

    @Transactional
    public CourseView create(CourseInput input) {
        Course course = new Course(input.title().strip(), input.description(),
                require(categories, input.categoryId(), "Категория"), access.teacher(input.teacherId()));
        course.replaceTags(findTags(input.tagIds()));
        return view(courses.save(course));
    }

    @Transactional
    public CourseView update(long id, CourseInput input) {
        Course course = access.course(id);
        course.update(input.title().strip(), input.description(),
                require(categories, input.categoryId(), "Категория"), access.teacher(input.teacherId()));
        course.replaceTags(findTags(input.tagIds()));
        return view(course);
    }

    @Transactional
    public void delete(long id) {
        courses.delete(access.course(id));
    }

    private List<Tag> findTags(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<Tag> found = tags.findAllById(ids);
        if (found.size() != ids.size()) {
            throw PlatformException.invalid("Один или несколько тегов не существуют.");
        }
        return found;
    }

    private static CourseView view(Course course) {
        var category = course.getCategory();
        var teacher = course.getTeacher();
        List<Named> tags = course.getTags().stream()
                .sorted(Comparator.comparing(Tag::getId)).map(tag -> new Named(tag.getId(), tag.getName())).toList();
        return new CourseView(course.getId(), course.getTitle(), course.getDescription(),
                new Named(category.getId(), category.getName()), new Named(teacher.getId(), teacher.getName()), tags);
    }
}
