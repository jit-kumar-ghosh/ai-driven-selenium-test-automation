import json
import os
import pathlib
import sys
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parents[1]
INPUT = ROOT / "input" / "user_stories.json"
OUTPUT = ROOT / "out" / "testcases.json"
PROMPT = ROOT / "genai" / "prompt.txt"


def main():
    api_key = os.getenv("OPENAI_API_KEY")
    if not api_key:
        sys.exit("Set OPENAI_API_KEY to use the optional LLM generator.")

    user_stories = json.loads(INPUT.read_text(encoding="utf-8"))
    system_prompt = PROMPT.read_text(encoding="utf-8")

    payload = {
        "model": os.getenv("OPENAI_MODEL", "gpt-4o-mini"),
        "temperature": 0.2,
        "messages": [
            {"role": "system", "content": system_prompt},
            {"role": "user", "content": json.dumps(user_stories)}
        ]
    }

    request = urllib.request.Request(
        "https://api.openai.com/v1/chat/completions",
        data=json.dumps(payload).encode("utf-8"),
        headers={
            "Authorization": f"Bearer {api_key}",
            "Content-Type": "application/json"
        },
        method="POST"
    )

    with urllib.request.urlopen(request, timeout=90) as response:
        result = json.loads(response.read().decode("utf-8"))

    content = result["choices"][0]["message"]["content"]
    # Remove optional Markdown JSON fences.
    content = content.strip()
    if content.startswith("```"):
        content = content.split("\n", 1)[1].rsplit("```", 1)[0].strip()

    test_data = json.loads(content)
    cases = test_data.get("test_cases", [])
    if not cases or any(not case.get("expected_results") for case in cases):
        sys.exit("Validation failed: each test case needs expected_results.")

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(json.dumps(test_data, indent=2), encoding="utf-8")
    print(f"Generated and validated: {OUTPUT}")


if __name__ == "__main__":
    main()
