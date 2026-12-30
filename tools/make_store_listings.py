"""Writes Play Store listing text and the 1024x500 feature graphic for every app.

    python tools/make_store_listings.py
"""
import json
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
STORE = ROOT / "store"
RED = "#C4161C"
EXISTING = {
    "malayalam": {"english": "Malayalam Calendar 2027", "native": "മലയാളം കലണ്ടർ 2027",
                  "city": "Thiruvananthapuram", "panchang": True, "birthday": "star", "horoscope": True},
    "gujarati": {"english": "Gujarati Calendar 2027", "native": "ગુજરાતી કેલેન્ડર 2027",
                 "city": "Ahmedabad", "panchang": True, "birthday": "tithi", "horoscope": True},
}


def apps():
    yield from EXISTING.items()
    for path in sorted((ROOT / "content" / "editions").glob("*/edition.json")):
        cfg = json.loads(path.read_text(encoding="utf-8"))
        panchang = cfg.get("panchang", True)
        yield cfg["id"], {
            "english": cfg["appNameEnglish"], "native": cfg["appName"], "city": cfg["city"]["english"],
            "panchang": panchang, "birthday": cfg.get("birthday", "none") if panchang else "none",
            "horoscope": False, "cycle": (cfg.get("cycleLine") or {}).get("label", [None, None])[1],
        }


def write(path: Path, text: str):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text.strip() + "\n", encoding="utf-8", newline="\n")


def listing(app: dict) -> dict:
    name = app["english"].replace(" Calendar 2027", "")
    bullets = ["The whole of 2027, month by month, in large clear type",
               "Festivals and public holidays, with search"]
    if app["panchang"]:
        bullets.append(f"Sunrise, sunset, tithi, nakshatra and Rahu Kalam, calculated for {app['city']}")
    else:
        bullets.append(f"Sunrise and sunset for {app['city']}")
    if app.get("cycle"):
        bullets.append(f"{app['cycle']} shown in every day box")
    bullets += ["Your own events with reminders", "Today and Month widgets for the home screen"]
    if app["birthday"] == "star":
        bullets.append("Birthdays by birth star")
    elif app["birthday"] == "tithi":
        bullets.append("Birthdays by tithi")
    if app["horoscope"]:
        bullets.append("Daily, monthly and yearly horoscope (needs internet)")
        offline = "The calendar works offline. Announcements and the horoscope use the internet."
    else:
        offline = "The calendar works offline. No account, no ads, no location permission."
    full = (
        f"{app['native']}\n{app['english']}\n\n"
        + "\n".join(f"• {b}" for b in bullets)
        + f"\n\n{offline}\n\n"
        + "Dates of some festivals differ between panchangams and local traditions. "
        + "Please confirm important dates locally. This is not a government publication."
    )
    short = f"{name} calendar for 2027 with festivals and holidays. Works offline."
    assert len(app["english"]) <= 30 and len(short) <= 80 and len(full) <= 4000, app["english"]
    return {"title": app["english"], "short_description": short, "full_description": full}


def feature_graphic(app_id: str, app: dict, out: Path):
    image = Image.new("RGB", (1024, 500), RED)
    logo_path = ROOT / "android" / "app" / "src" / app_id / "res" / "drawable-nodpi" / "brand_logo.webp"
    logo = Image.open(logo_path).convert("RGBA").resize((380, 380), Image.LANCZOS)
    image.paste(logo, (60, 60), logo)
    draw = ImageDraw.Draw(image)
    font = lambda size: ImageFont.truetype(str(ROOT / ".toolchain" / "fonts" / "NotoSerif-700.ttf"), size)
    name = app["english"].replace(" Calendar 2027", "")
    size = 84
    while draw.textlength(name, font=font(size)) > 500:
        size -= 4
    draw.text((490, 190), name, font=font(size), fill="white", anchor="lm")
    draw.text((490, 290), "Calendar 2027", font=font(60), fill="white", anchor="lm")
    image.save(out, optimize=True)


def main():
    count = 0
    for app_id, app in apps():
        folder = STORE / app_id
        for key, text in listing(app).items():
            write(folder / "en-IN" / f"{key}.txt", text)
        feature_graphic(app_id, app, folder / "feature-graphic-1024x500.png")
        icon = ROOT / "branding" / "generated-icons" / f"{app_id}-play-store-icon-512.png"
        Image.open(icon).convert("RGB").resize((512, 512)).save(folder / "icon-512.png", optimize=True)
        count += 1
    print(count, "listings written to", STORE)


if __name__ == "__main__":
    main()
