# springboot-extended-test-lib

[![CI](https://github.com/lrcortizo/springboot-extended-test-lib/actions/workflows/ci.yml/badge.svg)](https://github.com/lrcortizo/springboot-extended-test-lib/actions/workflows/ci.yml)

Utilities for Spring Boot tests:

- **Mock files:** create test objects from JSON or YAML files instead of building them by hand.
- **Annotations:** tag tests by component and run only the ones you need.
- **Messages:** common texts for assertions.

Requires Java 25 and Spring Boot 4.2. See the [changelog](CHANGELOG.md) to upgrade from a previous version.

## Installation

The library is not published in Maven Central. Install it in your local repository:

```bash
git clone https://github.com/lrcortizo/springboot-extended-test-lib.git
cd springboot-extended-test-lib
mvn install
```

And add it to your project. It already includes `spring-boot-starter-test`:

```xml
<dependency>
    <groupId>com.lrcortizo.springframework.boot</groupId>
    <artifactId>springboot-extended-test</artifactId>
    <version>2.0.0</version>
    <scope>test</scope>
</dependency>
```

## Mock files

Given this class and the file `src/test/resources/mocks/User_admin.json`:

```java
public record User(String name, LocalDate birthDate, List<String> roles) {
}
```

```json
{
  "name": "Admin",
  "birthDate": "1990-01-01",
  "roles": ["USER", "ADMIN"]
}
```

Load it with `MockService`:

```java
@ServiceTest
class UserServiceTest {

    private final MockService mockService = new MockService();

    @Test
    void should_return_admin() {
        User admin = mockService.mockClassFromJson(User.class, "admin");
        // ...
    }
}
```

The file name is built from the class name and an optional label:

| Call | File |
| --- | --- |
| `mockClassFromJson(User.class)` | `User.json` |
| `mockClassFromJson(User.class, "admin")` | `User_admin.json` |
| `mockClassFromYaml(User.class)` | `User.yaml` |
| `mockCollectionFromJson(User.class)` | `Users.json` |
| `mockCollectionFromYaml(User.class, "active")` | `Users_active.yaml` |

The test fails if the file doesn't exist, is not valid or has a property that the class doesn't have.

`saveJsonFileObject` and `saveYamlFileObject` create those files from an object, for example to save a real response the
first time:

```java
mockService.saveJsonFileObject(response, User.class, "admin");
```

### With Spring

`MockService` is auto-configured in tests annotated with `@SpringBootTest`, so it can be injected. In tests that don't
load the auto-configuration, import it:

```java
@ImportAutoConfiguration(ExtendedTestAutoConfiguration.class)
```

It can be configured in `src/test/resources/application.yaml`. These are the default values:

```yaml
spring:
  custom:
    extended-test:
      mocks-path: src/test/resources/mocks
      words-joiner: "_"
      collections-label: s
```

`new MockService()` always uses the default values. To change them without Spring, use
`new MockService(new ExtendedTestProperties(...))`.

## Annotations

They can be used in classes and methods:

| Annotation | Tag |
| --- | --- |
| `@ControllerTest` | `controller_test` |
| `@ServiceTest` | `service_test` |
| `@RepositoryTest` | `repository_test` |
| `@ExceptionTest` | `exception_test` |
| `@UtilityTest` | `utility_test` |

Run only the tests with a tag:

```bash
mvn test -Dgroups=service_test
```

## Messages

```java
assertEquals(expected, actual, TestOutput.msgUnMatch("user")); // user unmatched.
```

## License

[MIT](LICENSE)
