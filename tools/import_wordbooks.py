"""Extract the three local PDF wordbooks into a compact Android JSON asset.

Run from the repository root after installing pdfplumber:
    python tools/import_wordbooks.py
"""

from __future__ import annotations

import json
import hashlib
import re
from collections import OrderedDict
from pathlib import Path

import pdfplumber


ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "app" / "src" / "main" / "assets" / "wordbooks.json"
AUDIT = ROOT / "tmp" / "wordbooks" / "import_audit.json"

BOOKS = (
    {
        "id": "cet4",
        "name": "大学英语四级词库",
        "file": ROOT / "01.大学英语四级词汇完整带音标-可打印-可编辑-正序版.pdf",
        "numbered": True,
    },
    {
        "id": "cet6",
        "name": "大学英语六级词库",
        "file": ROOT / "大学英语六级词汇完整带音标-可打印-可编辑-正序版.pdf",
        "numbered": True,
    },
    {
        "id": "postgraduate_shared",
        "name": "考研英语共享词库",
        "file": ROOT / "考研英语5500词(正序版）.pdf",
        "numbered": False,
    },
)

WORD_RE = re.compile(r"^[A-Za-z][A-Za-z0-9 /'.()&-]*$")
SPACE_RE = re.compile(r"\s+")
POS_RE = re.compile(r"^([A-Za-z.&/]+)\s*")


def clean(value: object) -> str:
    if value is None:
        return ""
    return SPACE_RE.sub(" ", str(value).replace("\u00a0", " ")).strip()


def normalize_word(value: str) -> str:
    return clean(value).lower().replace("（", "(").replace("）", ")")


def normalize_ipa(value: str) -> str:
    value = clean(value)
    # A rare embedded-font extraction artifact observed in the source PDFs.
    value = value.replace("(cid:415)", "ti")
    if value and not value.startswith("/"):
        value = "/" + value
    if value and not value.endswith("/"):
        value += "/"
    return value


def split_pos(meaning: str) -> tuple[str, str]:
    match = POS_RE.match(meaning)
    if not match:
        return "", meaning
    return match.group(1), meaning[match.end():].strip()


def valid_word(word: str, ipa: str, meaning: str) -> bool:
    if not word or not ipa or not meaning or len(word) > 48:
        return False
    if word in {"单词", "序号"}:
        return False
    return bool(WORD_RE.fullmatch(word))


def extract_book(config: dict) -> tuple[list[dict], list[dict]]:
    records: OrderedDict[str, dict] = OrderedDict()
    rejected: list[dict] = []
    with pdfplumber.open(config["file"]) as pdf:
        for page_number, page in enumerate(pdf.pages, start=1):
            tables = page.extract_tables()
            if not tables:
                rejected.append({"page": page_number, "reason": "no_table"})
                continue
            for row in tables[0]:
                if not row:
                    continue
                if config["numbered"]:
                    if len(row) < 4 or not clean(row[0]).isdigit():
                        continue
                    order = int(clean(row[0]))
                    word, ipa, meaning = clean(row[1]), normalize_ipa(row[2]), clean(row[3])
                else:
                    if len(row) < 3:
                        continue
                    word, ipa, meaning = clean(row[0]), normalize_ipa(row[1]), clean(row[2])
                    order = len(records) + 1
                key = normalize_word(word)
                if not valid_word(word, ipa, meaning):
                    if word or ipa or meaning:
                        rejected.append({"page": page_number, "word": word, "ipa": ipa, "reason": "invalid_row"})
                    continue
                if key not in records:
                    part_of_speech, full_meaning = split_pos(meaning)
                    records[key] = {
                        "word": word,
                        "ipa": ipa,
                        "partOfSpeech": part_of_speech,
                        "meaning": full_meaning,
                        "order": order,
                    }
    return list(records.values()), rejected


def main() -> None:
    extracted: dict[str, list[dict]] = {}
    audit: dict[str, object] = {"books": {}, "rejected": {}}
    canonical: dict[str, dict] = {}

    for config in BOOKS:
        entries, rejected = extract_book(config)
        extracted[config["id"]] = entries
        audit["books"][config["id"]] = len(entries)
        audit["rejected"][config["id"]] = rejected
        # Later books intentionally win: postgraduate definitions are preferred
        # for words shared with CET books while memberships stay independent.
        for entry in entries:
            canonical[normalize_word(entry["word"])] = entry

    # Stable large IDs avoid collisions with historical demo rows and remain
    # deterministic when source order changes.
    word_ids = {
        key: int.from_bytes(hashlib.blake2b(key.encode("utf-8"), digest_size=8).digest(), "big") & 0x7FFF_FFFF_FFFF_FFFF
        for key in canonical
    }
    words = []
    for key in sorted(canonical):
        source = canonical[key]
        words.append(
            {
                "id": word_ids[key],
                "spelling": source["word"],
                "ipaUk": source["ipa"],
                "ipaUs": source["ipa"],
                "partOfSpeech": source["partOfSpeech"],
                "meaning": source["meaning"],
            }
        )

    books = []
    for config in BOOKS:
        entries = extracted[config["id"]]
        books.append(
            {
                "id": config["id"],
                "name": config["name"],
                "entries": [
                    {"wordId": word_ids[normalize_word(entry["word"])], "order": entry["order"]}
                    for entry in entries
                ],
            }
        )

    payload = {"version": 1, "words": words, "books": books}
    audit["globalUniqueWords"] = len(words)
    audit["assetBytes"] = None

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    AUDIT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    audit["assetBytes"] = OUTPUT.stat().st_size
    AUDIT.write_text(json.dumps(audit, ensure_ascii=False, indent=2), encoding="utf-8")

    print(json.dumps(audit["books"], ensure_ascii=False))
    print(f"global unique words: {len(words)}")
    print(f"asset: {OUTPUT} ({OUTPUT.stat().st_size} bytes)")
    print(f"audit: {AUDIT}")


if __name__ == "__main__":
    main()
