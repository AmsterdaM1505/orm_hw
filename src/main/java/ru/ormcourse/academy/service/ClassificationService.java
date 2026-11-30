package ru.ormcourse.academy.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.academy.dto.CatalogData.Named;
import ru.ormcourse.academy.entity.Category;
import ru.ormcourse.academy.entity.Tag;
import ru.ormcourse.academy.repository.CategoryRepository;
import ru.ormcourse.academy.repository.CourseRepository;
import ru.ormcourse.academy.repository.TagRepository;

import java.util.List;

import static ru.ormcourse.academy.service.PlatformAccess.require;

@Service
@Transactional(readOnly = true)
public class ClassificationService {
    private final CategoryRepository categories;
    private final TagRepository tags;
    private final CourseRepository courses;

    ClassificationService(CategoryRepository categories, TagRepository tags, CourseRepository courses) {
        this.categories = categories;
        this.tags = tags;
        this.courses = courses;
    }

    public List<Named> categories() {
        return categories.findAll(Sort.by("id")).stream().map(ClassificationService::view).toList();
    }

    public Named category(long id) {
        return view(require(categories, id, "Категория"));
    }

    @Transactional
    public Named addCategory(String input) {
        String name = input.strip();
        if (categories.existsByName(name)) {
            throw PlatformException.conflict("Категория с таким названием уже существует.");
        }
        return view(categories.save(new Category(name)));
    }

    @Transactional
    public Named updateCategory(long id, String input) {
        Category category = require(categories, id, "Категория");
        String name = input.strip();
        if (categories.existsByNameAndIdNot(name, id)) {
            throw PlatformException.conflict("Категория с таким названием уже существует.");
        }
        category.update(name);
        return view(category);
    }

    @Transactional
    public void deleteCategory(long id) {
        Category category = require(categories, id, "Категория");
        if (courses.existsByCategoryId(id)) {
            throw PlatformException.conflict("Категория используется в курсах.");
        }
        categories.delete(category);
    }

    public List<Named> tags() {
        return tags.findAll(Sort.by("id")).stream().map(ClassificationService::view).toList();
    }

    public Named tag(long id) {
        return view(require(tags, id, "Тег"));
    }

    @Transactional
    public Named addTag(String input) {
        String name = input.strip();
        if (tags.existsByName(name)) {
            throw PlatformException.conflict("Тег с таким названием уже существует.");
        }
        return view(tags.save(new Tag(name)));
    }

    @Transactional
    public Named updateTag(long id, String input) {
        Tag tag = require(tags, id, "Тег");
        String name = input.strip();
        if (tags.existsByNameAndIdNot(name, id)) {
            throw PlatformException.conflict("Тег с таким названием уже существует.");
        }
        tag.update(name);
        return view(tag);
    }

    @Transactional
    public void deleteTag(long id) {
        Tag tag = require(tags, id, "Тег");
        if (courses.existsByTagsId(id)) {
            throw PlatformException.conflict("Тег используется в курсах.");
        }
        tags.delete(tag);
    }

    private static Named view(Category category) {
        return new Named(category.getId(), category.getName());
    }

    private static Named view(Tag tag) {
        return new Named(tag.getId(), tag.getName());
    }
}
