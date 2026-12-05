# SOFT410-TeamC-ECommerce — E-Commerce3

Gradle build of the given E-Commerce3 source code.

## Build & run
```bash
./gradlew clean build     # compile + run tests      (Windows: gradlew.bat clean build)
./gradlew test            # run JUnit 5 tests (+ JaCoCo coverage report)
./gradlew run             # run Main
```
Reports: `build/reports/tests/test/index.html`, `build/reports/jacoco/test/html/index.html`

Requires JDK 17+.

## Jenkins pipeline (T8)
The `Jenkinsfile` builds, tests and publishes the reports in one pipeline:
**Checkout → Build → Test → Coverage → Package**, then publishes the JUnit results,
the JaCoCo coverage trend, and both HTML reports on the build page.

Setup (once):
1. Jenkins with JDK 17–24 on the agent (Gradle 8.14.3 does not run on JDK 25+).
2. Plugins: **Pipeline**, **Git**, **JUnit**, **JaCoCo**, **HTML Publisher**.
3. New Item → *Pipeline* → Definition: *Pipeline script from SCM* → Git →
   `https://github.com/Magor362/SOFT410-TeamC-ECommerce.git`, branch `*/main`, Script Path `Jenkinsfile`.
4. Build Now. Reports appear as *JUnit Test Report* and *JaCoCo Coverage Report* in the left menu.

If the HTML reports show unstyled, run this once in *Manage Jenkins → Script Console*:
`System.setProperty("hudson.model.DirectoryBrowserSupport.CSP", "")`
