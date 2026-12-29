"""Creates the Android flavour of every edition from ``content/editions/``.

Writes ``android/app/editions.json`` (read by Gradle) and, per edition, its interface
text, widget strings, launcher art, fonts and manifest under ``android/app/src/<id>/``.
Run after changing anything in ``content/editions/``:

    python tools/make_editions.py
"""
from __future__ import annotations

import glob
import html
import json
import re
import shutil
import subprocess
import tempfile
import urllib.request
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
EDITIONS = ROOT / "content" / "editions"
APP = ROOT / "android" / "app"
CONCEPTS = ROOT / "branding" / "regional-logo-concepts"
ICONS = ROOT / "branding" / "generated-icons"
FONT_CACHE = ROOT / ".toolchain" / "fonts"
EDGE = Path(r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe")
RED = "#C4161C"

ARTWORK = {
    "bengali": "Bengali", "hindi": "Hindi", "jain": "Jain Panchang", "kannada": "Kannada",
    "kashmiri": "Kashmiri", "konkani": "Konkani", "maithili": "Maithili", "manipuri": "Manipuri",
    "marathi": "Marathi", "nepali": "Nepali", "odia": "Odia", "punjabi": "Punjabi",
    "santali": "Santali", "sindhi": "Sindhi", "tamil": "Tamil", "telugu": "Telugu",
    "tibetan": "Tibetan Ladakhi", "tulu": "Tulu", "urdu": "Urdu-Hijri",
}
BACKGROUND = {"urdu": "#0B4A2B"}
FONT_FAMILY = {
    "hi": "Noto Serif Devanagari", "mr": "Noto Serif Devanagari", "ne": "Noto Serif Devanagari",
    "mai": "Noto Serif Devanagari", "gom": "Noto Serif Devanagari", "bn": "Noto Serif Bengali",
    "as": "Noto Serif Bengali", "ta": "Noto Serif Tamil", "te": "Noto Serif Telugu",
    "kn": "Noto Serif Kannada", "or": "Noto Serif Oriya", "pa": "Noto Serif Gurmukhi",
    "gu": "Noto Serif Gujarati", "ur": "Noto Naskh Arabic", "sd": "Noto Naskh Arabic",
}
WEIGHTS = {"regular": 400, "bold": 700}


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def write(path: Path, text: str):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8", newline="\n")


def kotlin(value: str) -> str:
    out = value.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$").replace("\n", "\\n")
    return f'"{out}"'


def android_string(value: str) -> str:
    return html.escape(value, quote=False).replace("\\", "\\\\").replace("'", "\\'").replace('"', '\\"')


def copy_keys() -> list[str]:
    source = (APP / "src/main/java/com/bharatcalendar/ui/copy/Copy.kt").read_text(encoding="utf-8")
    block = source[source.index("data class AppCopy("):source.index("val names: CalendarNames")]
    return re.findall(r"val (\w+): Copy,", block)


def malayalam_english() -> dict[str, str]:
    source = (APP / "src/main/java/com/bharatcalendar/ui/copy/Copy.kt").read_text(encoding="utf-8")
    block = source[source.index("val MalayalamCopy"):source.index("val GujaratiCopy")]
    literal = r'"((?:[^"\\]|\\.)*)"'
    found = re.findall(r"^    (\w+) = Copy\(\s*" + literal + r"\s*,\s*" + literal + r"\s*\)", block, re.M)
    return {k: v.replace("\\$", "$").replace('\\"', '"').replace("\\'", "'") for k, _, v in found}


def flavour_copy(cfg: dict) -> str:
    edition = cfg["id"]
    english = load(EDITIONS / "_strings" / "en.json")
    native = load(EDITIONS / "_strings" / f"{cfg['ui']}.json")
    other = malayalam_english()
    panchang = cfg.get("panchang", True)
    cycle = cfg.get("cycleLine")
    birthday = cfg.get("birthday", "none") if panchang else "none"
    suffix = "Star" if birthday == "star" else "Tithi"

    values: dict[str, tuple[str, str]] = {}
    for key in copy_keys():
        source = {"moonBirthday": f"moonBirthday{suffix}", "chooseBirthDay": f"chooseBirthDay{suffix}"}.get(key, key)
        if source in english:
            values[key] = (native[source], english[source])
        else:  # horoscope strings: the tab is hidden in these editions
            values[key] = (other.get(key, key), other.get(key, key))
    language = cfg["languageName"]
    values["appTitle"] = (cfg["appName"], cfg["appNameEnglish"])
    values["languageNativeOption"] = (language[0], language[1])
    values["languageEnglishOption"] = ("English", "English")
    values["languageBilingualOption"] = (f"{language[0]} + English", f"{language[1]} + English")
    values["referenceCity"] = (cfg["city"]["native"], cfg["city"]["english"])
    values["verificationCalculated"] = (native["dataStatusCalculated"], english["dataStatusCalculated"])
    if cycle:
        label = (cycle["label"][0], cycle["label"][1])
        values["nakshatra"] = label
        values["panchang"] = label

    def listing(items):
        return "listOf(" + ", ".join(kotlin(x) for x in items) + ")"

    lines = [f"    regionId = {kotlin(edition)},"]
    lines += [f"    {k} = Copy({kotlin(n)}, {kotlin(e)})," for k, (n, e) in values.items()]
    names = native["names"]
    lines += [
        "    names = CalendarNames(",
        f"        monthsNative = {listing(names['months'])},",
        f"        weekdaysNativeFull = {listing(names['weekdaysFull'])},",
        f"        weekdaysNativeShort = {listing(names['weekdaysShort'])}",
        "    ),",
    ]
    day_number = cfg.get("dayNumber", "tithi" if cfg["months"]["mode"] != "list" else "sequential")
    lines.append(f"    cellsShowNakshatra = {str(bool(cfg.get('cellNakshatra') or cycle)).lower()},")
    lines.append(f"    cellsShowDay = {str(day_number != 'none').lower()},")
    if day_number == "tithi":
        marks = ", ".join(f"Copy({kotlin(n)}, {kotlin(e)})" for n, e in cfg["pakshaMarks"])
        lines.append(f"    pakshaMarks = listOf({marks}),")
    if cfg.get("digits") and cfg["ui"] != "en":
        lines.append(f"    digitZero = '{cfg['digits']}',")
    lines.append(f"    weekdayTiny = {listing(cfg.get('weekdayTiny') or names['weekdayTiny'])},")
    lines.append(f"    birthday = BirthdayMode.{birthday.upper()},")
    lines.append(f"    rightToLeft = {str(cfg['ui'] in ('ur', 'sd')).lower()}")
    return (
        "// Generated by tools/make_editions.py from content/editions. Do not edit.\n"
        "package com.bharatcalendar.ui.copy\n\n"
        "internal val flavourCopy: AppCopy by lazy {\n"
        "  AppCopy(\n" + "\n".join(lines) + "\n  )\n}\n"
    )


def font(family: str, weight: int) -> Path:
    path = FONT_CACHE / f"{family.replace(' ', '')}-{weight}.ttf"
    if path.exists():
        return path
    url = f"https://fonts.googleapis.com/css2?family={family.replace(' ', '+')}:wght@{weight}"
    request = urllib.request.Request(url, headers={"User-Agent": "Mozilla/4.0"})
    css = urllib.request.urlopen(request, timeout=60).read().decode()
    link = re.search(r"url\((https://[^)]+\.ttf)\)", css)
    if not link:
        raise SystemExit(f"no TTF for {family} {weight}: {css[:200]}")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(urllib.request.urlopen(link[1], timeout=120).read())
    return path


def default_fonts():
    """A small Latin face in main; native-script editions override it."""
    from fontTools import subset

    for name, weight in WEIGHTS.items():
        out = APP / "src/main/res/font" / f"noto_serif_native_{name}.ttf"
        if out.exists():
            continue
        out.parent.mkdir(parents=True, exist_ok=True)
        subset.main([str(font("Noto Serif", weight)), f"--output-file={out}",
                     "--unicodes=U+0020-024F,U+02BC,U+2010-2027,U+20B9", "--layout-features=kern,liga"])


def rounded(image: Image.Image) -> Image.Image:
    image = image.convert("RGBA")
    scale = 4
    mask = Image.new("L", (image.width * scale, image.height * scale), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, mask.width - 1, mask.height - 1), radius=int(mask.width * 0.225), fill=255)
    image.putalpha(mask.resize(image.size, Image.LANCZOS))
    return image


def drawn_art(cfg: dict) -> Image.Image:
    """Plain calendar page for editions without supplied artwork."""
    # The calendar's own name (Parsi, not the Gujarati it is written in).
    word = cfg["appName"].split()[0]
    if word.isascii() and not cfg["languageName"][0].isascii():
        word = cfg["languageName"][0]
    name = html.escape(word)
    page = f"""<!doctype html><meta charset="utf-8"><style>
html,body{{margin:0;width:1254px;height:1254px;background:{RED};overflow:hidden}}
.p{{position:absolute;left:120px;top:170px;width:1014px;height:950px;background:#fff;border-radius:70px;overflow:hidden;
    font-family:'Nirmala UI','Noto Sans','Segoe UI',sans-serif;text-align:center;color:#141414}}
.h{{height:190px;background:#141414}}
.r{{position:absolute;top:100px;width:74px;height:180px;border-radius:40px;background:#fff;border:20px solid #141414;box-sizing:border-box}}
.n{{height:460px;display:flex;align-items:center;justify-content:center;font-weight:700;font-size:300px;white-space:nowrap}}
.y{{font-weight:800;font-size:250px;color:{RED};line-height:1}}
</style><div class="p"><div class="h"></div><div class="n">{name}</div><div class="y">2027</div></div>
<div class="r" style="left:330px"></div><div class="r" style="left:850px"></div>
<script>const n=document.querySelector('.n'),t=document.createElement('span');t.textContent=n.textContent;n.textContent='';n.append(t);
for(let s=300;t.offsetWidth>880&&s>60;s-=6)n.style.fontSize=s+'px';</script>"""
    with tempfile.TemporaryDirectory() as folder:
        source = Path(folder) / "art.html"
        shot = Path(folder) / "art.png"
        source.write_text(page, encoding="utf-8")
        subprocess.run([str(EDGE), "--headless=new", "--disable-gpu", "--hide-scrollbars",
                        "--force-device-scale-factor=1", f"--user-data-dir={folder}\\profile",
                        "--window-size=1254,1254", f"--screenshot={shot}", source.as_uri()],
                       check=True, capture_output=True, timeout=120)
        return Image.open(shot).convert("RGB").crop((0, 0, 1254, 1254))


def icons(cfg: dict):
    edition = cfg["id"]
    res = APP / "src" / edition / "res" / "drawable-nodpi"
    if (res / "ic_launcher_artwork.webp").exists() and (res / "brand_logo.webp").exists():
        return
    res.mkdir(parents=True, exist_ok=True)
    name = ARTWORK.get(edition)
    if name:
        art = Image.open(CONCEPTS / f"{name}.png").convert("RGB")
        art = art.crop((6, 6, art.width - 6, art.height - 6))
    else:
        art = drawn_art(cfg)
    canvas = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
    canvas.paste(rounded(art.resize((264, 264), Image.LANCZOS)), (84, 84))
    canvas.save(res / "ic_launcher_artwork.webp", quality=88, method=6)
    rounded(art.resize((384, 384), Image.LANCZOS)).save(res / "brand_logo.webp", quality=86, method=6)
    ICONS.mkdir(parents=True, exist_ok=True)
    art.resize((512, 512), Image.LANCZOS).save(ICONS / f"{edition}-play-store-icon-512.png", optimize=True)


def widget_previews():
    """Script-free previews in main; Malayalam and Gujarati keep their own."""
    from PIL import ImageFont

    res = APP / "src/main/res/drawable-nodpi"
    res.mkdir(parents=True, exist_ok=True)
    bold = str(font("Noto Serif", 700))
    for name, size in (("widget_today_preview", (360, 220)), ("widget_month_preview", (480, 560))):
        image = Image.new("RGBA", size, (0, 0, 0, 0))
        draw = ImageDraw.Draw(image)
        draw.rounded_rectangle((0, 0, size[0] - 1, size[1] - 1), radius=28, fill="white")
        draw.rounded_rectangle((0, 0, size[0] - 1, 84), radius=28, fill=RED)
        draw.rectangle((0, 50, size[0] - 1, 84), fill=RED)
        title = ImageFont.truetype(bold, 30)
        draw.text((size[0] / 2, 42), "April 2027", font=title, fill="white", anchor="mm")
        if "today" in name:
            draw.text((size[0] / 2, 152), "15", font=ImageFont.truetype(bold, 96), fill=RED, anchor="mm")
        else:
            number = ImageFont.truetype(bold, 24)
            for day in range(1, 31):
                cell = day + 3
                x, y = 36 + (cell % 7) * 68, 130 + (cell // 7) * 84
                if day == 15:
                    draw.ellipse((x - 22, y - 22, x + 22, y + 22), fill=RED)
                colour = "white" if day == 15 else RED if cell % 7 == 0 else "#141414"
                draw.text((x, y), str(day), font=number, fill=colour, anchor="mm")
        image.save(res / f"{name}.webp", quality=90, method=6)


def make(cfg: dict) -> dict:
    edition = cfg["id"]
    source = APP / "src" / edition
    english = load(EDITIONS / "_strings" / "en.json")
    native = load(EDITIONS / "_strings" / f"{cfg['ui']}.json")
    write(source / "java/com/bharatcalendar/ui/copy/FlavourCopy.kt", flavour_copy(cfg))
    widget = {
        "app_name": cfg["appName"],
        "widget_today_name": native["widgetTodayName"],
        "widget_today_description": native["widgetTodayDescription"],
        "widget_month_name": native["widgetMonthName"],
        "widget_month_description": native["widgetMonthDescription"],
    }
    del english
    write(source / "res/values/strings.xml",
          '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
          + "".join(f'    <string name="{k}">{android_string(v)}</string>\n' for k, v in widget.items())
          + "</resources>\n")
    write(source / "res/values/colors.xml",
          '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
          f'    <color name="ic_launcher_background">{BACKGROUND.get(edition, RED)}</color>\n</resources>\n')
    # These editions have no horoscope tab, so they never need the network.
    write(source / "AndroidManifest.xml",
          '<?xml version="1.0" encoding="utf-8"?>\n'
          '<manifest xmlns:android="http://schemas.android.com/apk/res/android"\n'
          '    xmlns:tools="http://schemas.android.com/tools">\n'
          '    <uses-permission android:name="android.permission.INTERNET" tools:node="remove" />\n'
          "</manifest>\n")
    family = FONT_FAMILY.get(cfg["ui"])
    if family:
        for name, weight in WEIGHTS.items():
            target = source / "res/font" / f"noto_serif_native_{name}.ttf"
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(font(family, weight), target)
    icons(cfg)
    return {"id": edition, "applicationId": f"com.bharatcalendar.{edition}",
            "datasetId": f"{edition}-2027.1", "uiLocale": cfg["ui"]}


def main():
    default_fonts()
    widget_previews()
    registry = []
    for path in sorted(glob.glob(str(EDITIONS / "*" / "edition.json"))):
        cfg = load(Path(path))
        registry.append(make(cfg))
        print("made", cfg["id"])
    write(APP / "editions.json", json.dumps(registry, indent=1) + "\n")
    print(len(registry), "editions")


if __name__ == "__main__":
    main()
