# GenAI + Selenium QA Automation (Java)

Selenium and TestNG tests for SauceDemo, run in Chrome and Microsoft Edge in
parallel. An optional Python script uses OpenAI to draft test cases from user
stories.

## Workflows

### Test execution

`mvn test` runs the suite defined in [testng.xml](qa-pom/src/test/resources/testng.xml)
and writes the reports.

```mermaid
flowchart LR
    A[mvn test] --> B[TestNG suite]
    B --> C[Login test in Chrome]
    B --> D[Login test in Edge]
    C --> E[Results and screenshots]
    D --> E
    E --> F[TestNG report]
    E --> G[Allure report]
    E --> H[Reports folder]
```

### Adding a test with GenAI

The generator only drafts test cases. A developer reviews them and writes the
Java tests.

```mermaid
flowchart LR
    A[input/user_stories.json] --> B[generate_testcases.py]
    P[genai/prompt.txt] --> B
    B <--> O[OpenAI API]
    B --> C[out/testcases.json]
    C --> D[Developer review]
    D --> E[Page object and test in Java]
    E --> F[Register in testng.xml]
    F --> G[mvn test]
```

## Run with Docker

Docker is optional. It runs the tests against a Selenium Grid with Chrome and
Edge containers, so the only thing to install is
[Docker Desktop](https://www.docker.com/products/docker-desktop/) (or Docker
Engine with Compose v2). Running locally with `mvn test` works as before.

```mermaid
flowchart LR
    A[tests container] --> H[Selenium Grid hub]
    H --> C[Chrome node]
    H --> E[Edge node]
    A -->|docker compose cp| O[docker-output folder]
```

Start Docker Desktop, then run these from the project root:

```powershell
# build, start the Grid and run the tests
docker compose up --build --force-recreate --exit-code-from tests tests
docker compose cp tests:/output/. docker-output   # copy the reports to your machine
docker compose down                               # stop and remove the containers
```

The first run downloads several GB of images. Copy the reports before
`docker compose down`, because they are lost when the container is removed.

To run one test group, or run with visible browser windows, set these before
`docker compose up`. They stay set until you close the terminal.

```powershell
$env:TEST_GROUPS = "smoke"
$env:HEADLESS = "false"
```

| What | Where |
| --- | --- |
| Grid console | <http://localhost:4444> |
| Watch Chrome / Edge (with `HEADLESS=false`) | <http://localhost:7900> / <http://localhost:7901>, password `secret` |
| Allure report | `docker-output/<run>/allure-report/index.html` |
| TestNG report | `docker-output/<run>/surefire-reports/index.html` |
| Screenshots and latest result | `docker-output/<run>/Reports/` |

Reports are copied into `docker-output/<date-time>/` (UTC). The Edge image is
available for x86-64 only, so on ARM machines it runs under emulation.

To run the tests from your machine against the Docker Grid:

```powershell
docker compose up -d selenium-hub chrome edge
mvn test "-DgridUrl=http://localhost:4444"
```

## Jenkins CI

The [Jenkinsfile](Jenkinsfile) runs the tests headless:

| Build | Test groups |
| --- | --- |
| Pull request into `master` or `develop` | `smoke` |
| Push or merge to `master` or `develop` | `smoke` |
| Daily run on `master` | `smoke` and `regression` |

Each build publishes the test results and keeps the screenshots and reports as
build artifacts. Pull requests into other branches skip the tests, and their
builds can still show as passed.

Tag every new test with its group, for example `@Test(groups = "regression")`.
A test without a group does not run in Jenkins. To run one group locally:

```powershell
mvn test "-Dgroups=smoke"
```

### Agent requirements

The Jenkins agent needs JDK 17 or later, Maven, Git, Google Chrome and Microsoft
Edge. `mvn` must be on the `PATH` of the account that runs Jenkins. Install the
Allure CLI for that account too if you want the Allure report.

### Job setup (once)

1. Install the **Pipeline**, **GitHub Branch Source** and **JUnit** plugins.
2. Create a **Multibranch Pipeline** job and add this GitHub repository as a
   **GitHub** branch source, with a personal access token as the credential.
3. Under **Behaviors**, set branch discovery to **Exclude branches that are also
   filed as PRs**, so a pull request is not built twice.
4. Trigger builds on pull requests in one of two ways:
   - **Webhook** (Jenkins reachable from the internet): in the GitHub repository
     settings, add `https://<jenkins-url>/github-webhook/` with the **Pull
     requests** and **Pushes** events.
   - **Polling** (local Jenkins): in the job, enable **Periodically if not
     otherwise run** with an interval of a few minutes.
5. Run **Scan Repository Now**.

The daily run starts between 02:00 and 02:59 in the Jenkins server's time zone.
It is registered after `master` has been built once.

## Prerequisites

| Tool | Version | Needed for |
| --- | --- | --- |
| JDK | 17 or later | Running the tests |
| Maven | 3.8 or later | Building and running the tests |
| Google Chrome | Current | Running the tests |
| Microsoft Edge | Current | Running the tests |
| Node.js and npm | Tested with Node.js 22.14.0 | Allure report (optional) |
| Allure CLI | 3.22.1 | Allure report (optional) |
| Python | 3.10 or later | GenAI generator (optional) |
| OpenAI API key | - | GenAI generator (optional) |

Maven downloads the Java libraries, and Selenium Manager resolves the browser
drivers. The Python script uses only the standard library, so there is nothing
to `pip install`.

## Commands

Run all commands from the project root. They are written for Windows
PowerShell.

### Check the installation

```powershell
java -version
mvn -version
python --version
node --version
```

### Install the Allure CLI (once)

```powershell
npm.cmd install --global allure@3.22.1
allure.cmd --version
```

### Run the tests

```powershell
mvn test                          # visible browsers
mvn test "-Dheadless=true"        # no browser windows
mvn clean test "-Dheadless=true"  # fresh run, clears target/
```

### Open the reports

The Allure report is generated automatically after each run if the Allure CLI
is installed.

```powershell
Start-Process .\allure-report\index.html                         # Allure dashboard
Start-Process .\target\surefire-reports\index.html               # TestNG report
Start-Process .\target\surefire-reports\emailable-report.html    # TestNG summary
Get-Content .\Reports\execution_report.json                      # latest result
Start-Process .\Reports\TC-001.png                               # login screenshot
```

To rebuild the Allure report without rerunning the tests:

```powershell
allure.cmd generate target/allure-results --clean
```

### Generate draft test cases

This sends the prompt and all user stories to OpenAI and overwrites
`out/testcases.json`. Keep credentials and sensitive data out of the stories.

```powershell
$env:OPENAI_API_KEY = "<your-api-key>"
$env:OPENAI_MODEL = "gpt-4o-mini"   # optional, this is the default
python .\genai\generate_testcases.py
Get-Content .\out\testcases.json
```

Do not copy the generated file over
[qa-pom/src/test/resources/testcases.json](qa-pom/src/test/resources/testcases.json).
The two files have different formats.

### macOS and Linux

| Windows | macOS / Linux |
| --- | --- |
| `npm.cmd`, `allure.cmd` | `npm`, `allure` |
| `python` | `python3` |
| `Start-Process <file>` | `open <file>` (macOS), `xdg-open <file>` (Linux) |
| `Get-Content <file>` | `cat <file>` |
| `$env:NAME = "value"` | `export NAME="value"` |

The [scripts](scripts) folder has shortcuts for running the tests
(`test.bat`, `test.sh`) and the generator (`generate.bat`, `generate.sh`).
