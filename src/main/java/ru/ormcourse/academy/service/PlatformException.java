package ru.ormcourse.academy.service;

public final class PlatformException extends RuntimeException {
    public enum Kind {
        NOT_FOUND, INVALID, FORBIDDEN, CONFLICT
    }

    private final Kind kind;

    private PlatformException(Kind kind, String message) {
        super(message);
        this.kind = kind;
    }

    public Kind getKind() {
        return kind;
    }

    public static PlatformException notFound(String resource, long id) {
        return new PlatformException(Kind.NOT_FOUND, resource + " с ID " + id + " не найден.");
    }

    public static PlatformException invalid(String message) {
        return new PlatformException(Kind.INVALID, message);
    }

    public static PlatformException forbidden(String message) {
        return new PlatformException(Kind.FORBIDDEN, message);
    }

    public static PlatformException conflict(String message) {
        return new PlatformException(Kind.CONFLICT, message);
    }
}
