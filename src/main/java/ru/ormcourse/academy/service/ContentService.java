package ru.ormcourse.academy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.academy.dto.CatalogData.LessonInput;
import ru.ormcourse.academy.dto.CatalogData.LessonView;
import ru.ormcourse.academy.dto.CatalogData.MaterialInput;
import ru.ormcourse.academy.dto.CatalogData.MaterialView;
import ru.ormcourse.academy.dto.CatalogData.ModuleInput;
import ru.ormcourse.academy.dto.CatalogData.ModuleView;
import ru.ormcourse.academy.dto.CatalogData.SessionInput;
import ru.ormcourse.academy.dto.CatalogData.SessionView;
import ru.ormcourse.academy.entity.ClassSession;
import ru.ormcourse.academy.entity.CourseModule;
import ru.ormcourse.academy.entity.Lesson;
import ru.ormcourse.academy.entity.LessonMaterial;
import ru.ormcourse.academy.repository.ClassSessionRepository;
import ru.ormcourse.academy.repository.CourseModuleRepository;
import ru.ormcourse.academy.repository.LessonMaterialRepository;
import ru.ormcourse.academy.repository.LessonRepository;

import java.util.List;

import static ru.ormcourse.academy.service.PlatformAccess.require;

@Service
@Transactional(readOnly = true)
public class ContentService {
    private final CourseModuleRepository modules;
    private final LessonRepository lessons;
    private final LessonMaterialRepository materials;
    private final ClassSessionRepository sessions;
    private final PlatformAccess access;

    ContentService(CourseModuleRepository modules, LessonRepository lessons, LessonMaterialRepository materials,
                   ClassSessionRepository sessions, PlatformAccess access) {
        this.modules = modules;
        this.lessons = lessons;
        this.materials = materials;
        this.sessions = sessions;
        this.access = access;
    }

    public List<ModuleView> modules(long courseId) {
        access.course(courseId);
        return modules.findAllByCourseIdOrderByPositionAscIdAsc(courseId).stream().map(ContentService::moduleView).toList();
    }

    public ModuleView module(long id) {
        return moduleView(require(modules, id, "Модуль"));
    }

    @Transactional
    public ModuleView addModule(long courseId, ModuleInput input) {
        var course = access.course(courseId);
        return moduleView(modules.save(new CourseModule(course, input.title().strip(), input.description(), input.position())));
    }

    @Transactional
    public ModuleView updateModule(long id, ModuleInput input) {
        CourseModule module = require(modules, id, "Модуль");
        module.update(input.title().strip(), input.description(), input.position());
        return moduleView(module);
    }

    @Transactional
    public void deleteModule(long id) {
        modules.delete(require(modules, id, "Модуль"));
    }

    static ModuleView moduleView(CourseModule module) {
        return new ModuleView(module.getId(), module.getCourse().getId(), module.getTitle(),
                module.getDescription(), module.getPosition());
    }

    public List<LessonView> lessons(long moduleId) {
        require(modules, moduleId, "Модуль");
        return lessons.findAllByModuleIdOrderByPositionAscIdAsc(moduleId).stream().map(ContentService::lessonView).toList();
    }

    public LessonView lesson(long id) {
        return lessonView(require(lessons, id, "Урок"));
    }

    @Transactional
    public LessonView addLesson(long moduleId, LessonInput input) {
        var module = require(modules, moduleId, "Модуль");
        return lessonView(lessons.save(new Lesson(module, input.title().strip(), input.content(), input.position())));
    }

    @Transactional
    public LessonView updateLesson(long id, LessonInput input) {
        Lesson lesson = require(lessons, id, "Урок");
        lesson.update(input.title().strip(), input.content(), input.position());
        return lessonView(lesson);
    }

    @Transactional
    public void deleteLesson(long id) {
        lessons.delete(require(lessons, id, "Урок"));
    }

    static LessonView lessonView(Lesson lesson) {
        return new LessonView(lesson.getId(), lesson.getModule().getId(), lesson.getTitle(),
                lesson.getContent(), lesson.getPosition());
    }

    public List<MaterialView> materials(long lessonId) {
        require(lessons, lessonId, "Урок");
        return materials.findAllByLessonIdOrderByIdAsc(lessonId).stream().map(ContentService::materialView).toList();
    }

    public MaterialView material(long id) {
        return materialView(require(materials, id, "Материал"));
    }

    @Transactional
    public MaterialView addMaterial(long lessonId, MaterialInput input) {
        var lesson = require(lessons, lessonId, "Урок");
        return materialView(materials.save(new LessonMaterial(lesson, input.title().strip(), input.url())));
    }

    @Transactional
    public MaterialView updateMaterial(long id, MaterialInput input) {
        LessonMaterial material = require(materials, id, "Материал");
        material.update(input.title().strip(), input.url());
        return materialView(material);
    }

    @Transactional
    public void deleteMaterial(long id) {
        materials.delete(require(materials, id, "Материал"));
    }

    static MaterialView materialView(LessonMaterial material) {
        return new MaterialView(material.getId(), material.getLesson().getId(), material.getTitle(), material.getUrl());
    }

    public List<SessionView> sessions(long courseId) {
        access.course(courseId);
        return sessions.findAllByCourseIdOrderByStartsAtAscIdAsc(courseId).stream().map(ContentService::sessionView).toList();
    }

    public SessionView session(long id) {
        return sessionView(require(sessions, id, "Занятие"));
    }

    @Transactional
    public SessionView addSession(long courseId, SessionInput input) {
        validateSchedule(input);
        var course = access.course(courseId);
        return sessionView(sessions.save(new ClassSession(course, input.title().strip(), input.startsAt(), input.endsAt(), input.meetingUrl())));
    }

    @Transactional
    public SessionView updateSession(long id, SessionInput input) {
        ClassSession session = require(sessions, id, "Занятие");
        validateSchedule(input);
        session.update(input.title().strip(), input.startsAt(), input.endsAt(), input.meetingUrl());
        return sessionView(session);
    }

    @Transactional
    public void deleteSession(long id) {
        sessions.delete(require(sessions, id, "Занятие"));
    }

    static SessionView sessionView(ClassSession session) {
        return new SessionView(session.getId(), session.getCourse().getId(), session.getTitle(),
                session.getStartsAt(), session.getEndsAt(), session.getMeetingUrl());
    }

    private static void validateSchedule(SessionInput input) {
        if (!input.endsAt().isAfter(input.startsAt())) {
            throw PlatformException.invalid("Время окончания занятия должно быть позже времени начала.");
        }
    }
}
