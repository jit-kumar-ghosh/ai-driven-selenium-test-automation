# GenAI + Selenium QA Automation (Java)

The Java suite uses Selenium and TestNG to check that a valid SauceDemo login
opens the Products page. An optional Python script uses OpenAI to draft new
test cases from user stories. A developer reviews those drafts and implements
the approved scenarios in Java.

Run all commands from the project root, the folder containing [pom.xml](pom.xml).

## Run the login test and open the TestNG report

Install JDK 17+, Maven 3.8+, Google Chrome and Microsoft Edge. Selenium
Manager resolves browser drivers when needed. The included test runs without
Python or an API key.

### Windows PowerShell

```powershell
mvn test
Start-Process .\target\surefire-reports\index.html
```

### macOS or Linux

Run `mvn test`, then open the report with the command for your system.

| System | Command |
| --- | --- |
| macOS | `open target/surefire-reports/index.html` |
| Linux desktop | `xdg-open target/surefire-reports/index.html` |

The suite runs the login test in Chrome and Microsoft Edge in parallel. To run
local browsers without a visible browser window, use `mvn test "-Dheadless=true"`.
The suite currently includes only [LoginTest](qa-pom/src/test/java/com/example/qapom/tests/LoginTest.java).

## Generate and open the Allure dashboard

Maven runs the Allure TestNG adapter alongside TestNG's built-in reports.
The adapter writes the test status, steps and browser screenshot to
`target/allure-results/`. The Allure CLI builds the HTML dashboard from those files.

Install the CLI once on a machine with Node.js and npm. This project was
tested with Node.js 22.14.0 and Allure CLI 3.22.1.

```powershell
npm.cmd install --global allure@3.22.1
allure.cmd --version
```

Maven registers a TestNG listener that generates the HTML dashboard when
testing finishes, including after assertion failures. CLI errors produce a
warning and leave the test outcome unchanged. For a fresh run in PowerShell, use

```powershell
mvn clean test "-Dheadless=true"
Start-Process .\allure-report\index.html
```

To rebuild the dashboard without rerunning tests, use
`allure.cmd generate target/allure-results --clean`. `mvn clean` clears
previous results under `target/`, and `--clean` replaces the generated
`allure-report/` folder. Keep manual files outside both directories.

On macOS or Linux, use `npm` and `allure` without the `.cmd` suffix. Open
`allure-report/index.html` with `open` on macOS or `xdg-open` on Linux.

[allurerc.json](allurerc.json) embeds the report in a single HTML file.
Open **Login smoke test** and select **A valid login opens the Products page**
to see the steps and **TC-001 browser screenshot**. Review screenshots before
sharing the file.

## Where to find results

| File | What to check |
| --- | --- |
| `allure-report/index.html` | Allure dashboard with test steps, timings and the browser screenshot |
| `target/surefire-reports/index.html` | Interactive TestNG report with test results, timings and failure details |
| `target/surefire-reports/emailable-report.html` | Compact HTML summary |
| `Reports/execution_report.json` | Latest result written by the Java reporter |
| `Reports/TC-001.png` | Browser screenshot from the login test |

To open the summary or inspect the login result in PowerShell, run

```powershell
Start-Process .\target\surefire-reports\emailable-report.html
Get-Content .\Reports\execution_report.json
Start-Process .\Reports\TC-001.png
```

If Maven stops before the tests run, existing reports may be from an earlier
run. Check the file timestamps against the Maven output.

## Add a new scenario with GenAI

### 1. Write a user story

Add an entry to the `user_stories` array in [input/user_stories.json](input/user_stories.json).
Use a unique ID and describe the expected behavior. For example, add this
object after the login story, separating the two objects with a comma.

```json
{
  "id": "US-002",
  "title": "Sort products by price",
  "story": "As a shopper, I want to select Price (low to high) and see all products in ascending price order."
}
```

### 2. Generate draft test cases

Use Python 3.10+ and an OpenAI API key. The [generator](genai/generate_testcases.py)
sends **all stories** and the [prompt](genai/prompt.txt) to OpenAI on every run.
Each successful run replaces `out/testcases.json`. Save any edits you want to
keep before regenerating. Keep credentials and sensitive data out of stories.

In PowerShell, enter the key at the hidden prompt if it is not already set.

```powershell
if (-not $env:OPENAI_API_KEY) {
    $key = Read-Host "OpenAI API key" -AsSecureString
    $env:OPENAI_API_KEY = [System.Net.NetworkCredential]::new("", $key).Password
}
python .\genai\generate_testcases.py
```

In Bash on macOS or Linux, use

```bash
if [ -z "$OPENAI_API_KEY" ]; then
    read -rs -p "OpenAI API key: " OPENAI_API_KEY
    echo
fi
export OPENAI_API_KEY
python3 genai/generate_testcases.py
```

The script reads the environment variable from the current terminal. It does
not load a `.env` file. Never commit an API key.

### 3. Review the draft

After the generator prints `Generated and validated`, open the file in VS Code
with `code out/testcases.json`, or list the cases in PowerShell.

```powershell
(Get-Content -Raw .\out\testcases.json | ConvertFrom-Json).test_cases |
    Select-Object id, title, expected_results
```

Check the steps and expected results against the user story. Compare them
with existing tests to avoid automating the same scenario twice. Generated
IDs can repeat across runs. Reserve `TC-001` for the existing login test and
choose an unused ID for each new automated test.

Git ignores `out/testcases.json`, so it will not appear in Source Control.

### 4. Implement the approved scenario in Java

**Keep the two JSON files separate.** The generator produces Gherkin steps
and expected results. The [Java test data](qa-pom/src/test/resources/testcases.json)
supplies `username`, `password` and `expected_title` to the login test.
Copying the draft over the Java file would break that test.

For the price sorting example, the developer would take these steps.

1. Add methods to [InventoryPage](qa-pom/src/test/java/com/example/qapom/pages/InventoryPage.java)
   to read product prices and select **Price (low to high)**.
2. Add a TestNG test in the [tests directory](qa-pom/src/test/java/com/example/qapom/tests).
   Log in, capture the original prices, apply the sort and compare the displayed
   prices with a numerically sorted copy of the original list.
3. Supply any data the new test needs. The current login test reads only the
   first entry in the Java data file, so adding a JSON entry alone runs no new test.
4. Register the new test class in [testng.xml](qa-pom/src/test/resources/testng.xml).
5. Run `mvn test` and open the HTML report. Confirm that the new test appears
   alongside the login test and review any failures.
