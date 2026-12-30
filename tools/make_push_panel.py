"""Writes the list of apps (names and small icons) into server/appadmin/apppush.php.

    python tools/make_push_panel.py
"""
import base64
import io
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
PANEL = ROOT / "server" / "appadmin" / "apppush.php"
START = "/* <apps> written by tools/make_push_panel.py */\n"
END = "/* </apps> */"
EXISTING = {"malayalam": ("Malayalam", "മലയാളം"), "gujarati": ("Gujarati", "ગુજરાતી")}


def icon(app: str) -> str:
    image = Image.open(ROOT / "branding" / "generated-icons" / f"{app}-play-store-icon-512.png")
    buffer = io.BytesIO()
    image.convert("RGB").resize((64, 64), Image.LANCZOS).save(buffer, "WEBP", quality=75, method=6)
    return "data:image/webp;base64," + base64.b64encode(buffer.getvalue()).decode()


def apps() -> dict:
    found = {app: {"name": name, "native": native} for app, (name, native) in EXISTING.items()}
    for entry in json.loads((ROOT / "android" / "app" / "editions.json").read_text(encoding="utf-8")):
        cfg = json.loads((ROOT / "content" / "editions" / entry["id"] / "edition.json").read_text(encoding="utf-8"))
        found[entry["id"]] = {
            "name": cfg["appNameEnglish"].replace(" Calendar 2027", ""),
            "native": cfg["languageName"][0],
        }
    for app, info in found.items():
        info["icon"] = icon(app)
    return dict(sorted(found.items(), key=lambda item: item[1]["name"]))


def main():
    text = PANEL.read_text(encoding="utf-8")
    head, rest = text.split(START, 1)
    tail = rest.split(END, 1)[1]
    data = json.dumps(apps(), ensure_ascii=False, indent=0, separators=(",", ":"))
    block = f"$APPS = json_decode(<<<'JSON'\n{data}\nJSON\n, true);\n"
    PANEL.write_text(head + START + block + END + tail, encoding="utf-8", newline="\n")
    print(len(json.loads(data)), "apps written to", PANEL)


if __name__ == "__main__":
    main()
