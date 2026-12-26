# Changelog

Versions follow [Semantic Versioning](https://semver.org).

## 2.0.0

### Breaking changes

- Java 25 and Spring Boot 4.2 are required, and mock files are read with Jackson 3.
- Mock files need their extension: `User_admin.json` instead of `User_admin`. If the extension was part of the label,
  remove it from the label.
- `MockService` methods are renamed from `...FromJSON` and `...FromYAML` to `...FromJson` and `...FromYaml`.
- Collections are returned as a `List`.
- The test fails if a mock file can't be saved. The error was only logged.
- `MockMapper`, `TestClassMapper` and the object mapper builders are removed. Use `MockService`.
- The library no longer registers an `ObjectMapper` bean, which could replace the one of the application.
- `rest-assured` and `jackson-module-jaxb-annotations` are no longer included. Add them to your project if you use them.

### Added

- `new MockService()`, to use it in tests without a Spring context.
- `saveJsonFileObject` and `saveYamlFileObject` without label. They also create the folder if it doesn't exist.
- Autocompletion of the configuration properties in the IDE.
- Tests and continuous integration.

### Fixed

- The auto-configuration failed because it didn't register all the beans that it needs.
- The library couldn't be packaged with `mvn package` or `mvn install`.
- The default path of the mock files only worked on Windows.
- A missing mock file is reported with its full path.

## 1.2.0 and earlier

See the [tags](https://github.com/lrcortizo/springboot-extended-test-lib/tags).
