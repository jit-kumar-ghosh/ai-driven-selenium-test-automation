# GenAI + Selenium QA Automation (Java)

This project turns user stories into test cases with an optional LLM step,
then runs a SauceDemo login test using Java, Selenium, TestNG, and Page Objects.

## Requirements

- JDK 17+
- Maven 3.8+
- Google Chrome
- Python 3.10+ only if using the optional generator
- OpenAI API key only if regenerating test cases

## Run the included sample test

From the project root:

    mvn test

The test uses the included `qa-pom/src/test/resources/testcases.json`.
Selenium Manager will obtain the compatible Chrome driver when needed.

## Optional: generate test cases

Set the API key, then run the Python generator:

macOS/Linux:
export OPENAI_API_KEY="your-key"
python3 genai/generate_testcases.py

PowerShell:
$env:OPENAI_API_KEY="your-key"
python genai/generate_testcases.py

The generator writes `out/testcases.json`. Review the generated output, then
copy it to `qa-pom/src/test/resources/testcases.json` before running `mvn test`.

## Reports

After the test, see:

- `Reports/execution_report.json`
- `Reports/TC-001.png`

Do not commit API keys or generated secrets.
