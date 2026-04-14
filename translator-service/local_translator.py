import json
import sys


def main() -> int:
    try:
        from transformers import AutoModelForSeq2SeqLM, AutoTokenizer
    except ImportError:
        print("Transformers is not installed. Run: pip install transformers sentencepiece torch", file=sys.stderr)
        return 1

    if len(sys.argv) < 4:
        print("Usage: python local_translator.py <text> <sourceLanguage> <targetLanguage>", file=sys.stderr)
        return 1

    text = sys.argv[1]
    source_language = sys.argv[2]
    target_language = sys.argv[3]

    model_name = "facebook/nllb-200-distilled-600M"
    tokenizer = AutoTokenizer.from_pretrained(model_name)
    model = AutoModelForSeq2SeqLM.from_pretrained(model_name)

    # NLLB does not have a dedicated Darija code, so this uses Modern Standard Arabic as the closest available target.
    source_code = "eng_Latn"
    target_code = "arb_Arab"

    tokenizer.src_lang = source_code
    inputs = tokenizer(text, return_tensors="pt")
    translated_tokens = model.generate(
        **inputs,
        forced_bos_token_id=tokenizer.convert_tokens_to_ids(target_code),
        max_length=128
    )
    translated_text = tokenizer.batch_decode(translated_tokens, skip_special_tokens=True)[0]

    print(json.dumps({
        "translated_text": translated_text,
        "source_language": source_language,
        "target_language": target_language,
        "model": model_name
    }))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
