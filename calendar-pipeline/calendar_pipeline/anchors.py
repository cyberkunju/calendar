"""Confirmed 2027 anchors used to validate the generated datasets.

Every anchor below is a date that an external authority *does* publish for 2027
(the 2027 Rashtriya Panchang Saka-1948 edition up to 2027-04-20, and two agreeing
panchang publishers afterwards).  They are **expectations for tests**, never inputs
to the generator: if the astronomy disagrees with an anchor the build reports it
(see the validation report) instead of being bent to match.
"""

from __future__ import annotations

#: date -> fragment of the expected English festival name.
MALAYALAM_ANCHORS: dict[str, str] = {
    "2027-01-15": "Makaravilakku",
    "2027-01-26": "Republic Day",
    "2027-03-06": "Maha Shivaratri",
    "2027-03-10": "Id-ul-Fitr",
    "2027-03-26": "Good Friday",
    "2027-03-28": "Easter Sunday",
    "2027-04-14": "Ambedkar Jayanti",
    "2027-04-15": "Vishu",
    "2027-05-01": "May Day",
    "2027-05-17": "Bakrid",
    "2027-08-02": "Karkidaka Vavu",
    "2027-08-15": "Independence Day",
    "2027-08-18": "Chingam 1",
    "2027-08-24": "Ashtami Rohini",
    "2027-08-25": "Krishna Janmashtami",
    "2027-09-04": "Kerala Vinayaka Chaturthi",
    "2027-09-11": "First Onam",
    "2027-09-12": "Thiruvonam",
    "2027-10-09": "Mahanavami",
    "2027-10-10": "Vijayadashami",
    "2027-10-28": "Deepavali",
    "2027-12-09": "Guruvayur Ekadasi",
    "2027-12-25": "Christmas",
    "2027-12-27": "Mandala Pooja",
}

GUJARATI_ANCHORS: dict[str, str] = {
    "2027-01-14": "Uttarayan",
    "2027-01-15": "Vasi Uttarayan",
    "2027-02-11": "Vasant Panchami",
    "2027-03-06": "Maha Shivaratri",
    "2027-03-10": "Ramzan Id",
    "2027-03-22": "Holika Dahan",
    "2027-03-23": "Holi",
    "2027-03-26": "Good Friday",
    "2027-04-07": "Chaitra Navratri",
    "2027-04-14": "Ambedkar Jayanti",
    "2027-04-15": "Ram Navami",
    "2027-05-17": "Bakrid",
    "2027-08-15": "Independence Day",
    "2027-08-17": "Raksha Bandhan",
    "2027-08-25": "Janmashtami",
    "2027-09-04": "Ganesh Chaturthi",
    "2027-09-30": "Shardiya Navratri",
    "2027-10-07": "Durga Ashtami",
    "2027-10-09": "Dussehra",
    "2027-10-26": "Vagh Baras",
    "2027-10-27": "Dhanteras",
    "2027-10-28": "Kali Chaudas",
    "2027-10-29": "Diwali",
    "2027-10-30": "Bestu Varas",
    "2027-10-31": "Bhai Beej",
    "2027-11-03": "Labh Pancham",
    "2027-11-13": "Dev Diwali",
    "2027-12-25": "Christmas",
}

#: Anchors that are disputed between sources; the dataset keeps the working value
#: but marks the row review-needed (conflicts A-01, A-02, A-04, A-05, A-06).
DISPUTED_ANCHORS: dict[str, str] = {
    "2027-08-18": "Chingam 1 review-needed: IMD rule-A reading gives 2027-08-17 (conflict A-01)",
    "2027-04-15": "Vishu review-needed: IMD principal-festival list prints 2027-04-14 (conflict A-02)",
    "2027-10-28": "Kerala Deepavali review-needed: CalendarLabs Kerala gives 2027-10-29 (conflict A-04)",
    "2027-10-09": "Gujarat Dussehra review-needed: CalendarLabs Gujarat gives 2027-10-10 (conflict A-06)",
    "2027-01-14": "Uttarayan review-needed: Gujarat holiday list gives 14 Jan, Drik observance is 15 Jan (conflict A-05)",
}


def anchors_for(region_key: str) -> dict[str, str]:
    if region_key == "malayalam":
        return MALAYALAM_ANCHORS
    if region_key == "gujarati":
        return GUJARATI_ANCHORS
    raise SystemExit(f"no anchors for region {region_key!r}")


def dataset_roundtrip_anchors(region_key: str) -> dict[str, str]:
    """Anchors that must hold in *any* year's output (era boundaries)."""
    if region_key == "malayalam":
        return {
            "2026-08-17": "Chingam 1",
            "2027-08-18": "Chingam 1",
            "2028-08-17": "Chingam 1",
        }
    return {
        "2026-11-10": "Bestu Varas",
        "2027-10-30": "Bestu Varas",
        "2028-10-19": "Bestu Varas",
    }
