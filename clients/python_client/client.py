import base64
import json
import urllib.request


API_URL = "http://localhost:8080/api/translate"
USERNAME = "student"
PASSWORD = "translator123"


def translate(text: str) -> dict:
    payload = json.dumps(
        {
            "text": text,
            "sourceLanguage": "English",
            "targetLanguage": "Moroccan Darija",
        }
    ).encode("utf-8")

    credentials = f"{USERNAME}:{PASSWORD}".encode("utf-8")
    encoded_credentials = base64.b64encode(credentials).decode("utf-8")

    request = urllib.request.Request(API_URL, data=payload, method="POST")
    request.add_header("Content-Type", "application/json")
    request.add_header("Authorization", f"Basic {encoded_credentials}")

    with urllib.request.urlopen(request) as response:
        return json.loads(response.read().decode("utf-8"))


if __name__ == "__main__":
    text = input("Enter text to translate: ").strip()
    result = translate(text)
    print("\nTranslation:")
    print(result["translatedText"])
    print(f"Mode: {result['mode']}")
