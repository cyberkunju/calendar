"""India Calendar 2027 - offline calendar data pipeline.

Builds the Malayalam (Kollavarsham) and Gujarati (Vikram Samvat) datasets that ship
inside the Android app.  All dates are computed from the JPL DE421 ephemeris with the
Lahiri/Chitrapaksha ayanamsa; no calendar date is hard-coded.
"""

from __future__ import annotations

__version__ = "1.0.0"

__all__ = ["__version__"]
