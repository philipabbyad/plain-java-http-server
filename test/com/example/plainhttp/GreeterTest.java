package com.example.plainhttp;

/**
 * A "unit test" with no JUnit: just a main method that exits non-zero on failure.
 * This is all a test runner really is underneath. JUnit adds discovery, reports
 * and nicer assertions on top.
 *
 * Same package as Greeter, so it can call the package-private escapeJson().
 */
public class GreeterTest {

    private static int failures = 0;

    public static void main(String[] args) {
        check("default name", Greeter.greetingJson(null), "{\"message\": \"Hello, world!\"}");
        check("blank name", Greeter.greetingJson("  "), "{\"message\": \"Hello, world!\"}");
        check("given name", Greeter.greetingJson("Ada"), "{\"message\": \"Hello, Ada!\"}");
        check("escapes quotes", Greeter.greetingJson("a\"b"), "{\"message\": \"Hello, a\\\"b!\"}");

        check("query param", Greeter.queryParam("x=1&name=Ada", "name"), "Ada");
        check("url-decoded", Greeter.queryParam("name=Ada+Lovelace%21", "name"), "Ada Lovelace!");
        check("missing param", Greeter.queryParam("x=1", "name"), null);
        check("no query", Greeter.queryParam(null, "name"), null);

        if (failures > 0) {
            System.out.println(failures + " test(s) FAILED");
            System.exit(1);
        }
        System.out.println("All tests passed");
    }

    private static void check(String label, String actual, String expected) {
        boolean ok = expected == null ? actual == null : expected.equals(actual);
        if (!ok) failures++;
        System.out.println((ok ? "  PASS " : "  FAIL ") + label
                + (ok ? "" : "  expected=" + expected + " actual=" + actual));
    }
}
