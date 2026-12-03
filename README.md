# plain-java-http-server

A tiny JSON HTTP server in plain Java: no frameworks, no dependencies, no Maven or Gradle.
Just `javac`, `java` and `jar`, so every build step is visible.

Requires JDK 25+ (the full JDK, not just the runtime, because you need `javac`).

## Build, test, run

```sh
./build.sh              # compile, run tests, package out/app.jar
java -jar out/app.jar   # starts on port 8080 (pass a port number to change it)
```

In another terminal:

```sh
curl 'localhost:8080/hello'                     # {"message": "Hello, world!"}
curl 'localhost:8080/hello?name=Ada+Lovelace'   # {"message": "Hello, Ada Lovelace!"}
curl 'localhost:8080/health'                    # {"status": "ok"}
curl 'localhost:8080/time'                      # {"now": "2026-12-02T19:41:12.345Z"}
curl -i 'localhost:8080/nope'                   # 404
```

## Layout

```
src/com/example/plainhttp/Main.java       HTTP wiring: routes, port, response writing
src/com/example/plainhttp/Greeter.java    Pure logic: query parsing and JSON building
test/com/example/plainhttp/GreeterTest.java  Tests as a plain main() that exits 1 on failure
build.sh                                  The entire build, four commands
```

The directory path has to match the `package` line in each file. That's a Java rule,
not a Maven convention. Maven just adds the `main/java` level on top.

## How this maps to a Maven/Spring project

| Here                                  | Maven / Spring equivalent                   |
|---------------------------------------|---------------------------------------------|
| `javac -d out/classes ...`            | `mvn compile` (`target/classes`)            |
| `-cp out/classes` on the test compile | the `test` scope seeing main classes        |
| `GreeterTest.main` + exit code        | JUnit + Surefire failing the build          |
| `jar --main-class ...`                | maven-jar-plugin / Spring Boot fat jar      |
| `HttpServer.createContext("/hello")`  | `@GetMapping("/hello")`                     |
| `Greeter` kept separate from `Main`   | `@Service` kept separate from `@Controller` |

## Poke at it

- `unzip -l out/app.jar` shows that a jar is just a zip of `.class` files plus `META-INF/MANIFEST.MF`.
- `javap -c -cp out/classes com.example.plainhttp.Greeter` shows the bytecode.
- Add a route to `Main.java`, rerun `./build.sh`, then `curl` it.
