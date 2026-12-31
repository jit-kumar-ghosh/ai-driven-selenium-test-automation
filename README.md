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
