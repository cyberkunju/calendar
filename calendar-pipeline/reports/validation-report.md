# Validation report - malayalam-2027.5

**Result: PASS** (50/50 checks passed)

| Check | Result | Detail |
|---|---|---|
| `dataset.required_keys` | PASS | ok |
| `dataset.verification_label` | PASS | verification='calculated-and-cross-checked' |
| `dataset.timezone` | PASS | timezone='Asia/Kolkata' |
| `dataset.schema_version` | PASS | schemaVersion=1 |
| `dataset.reference_location` | PASS | {'name': 'Thiruvananthapuram', 'lat': 8.5241, 'lon': 76.9366, 'elevationM': 10.0} |
| `dataset.id_format` | PASS | datasetId='malayalam-2027.5' (expected <region>-2027.<revision>) |
| `days.coverage_count` | PASS | 1096 days for 2026-01-01..2028-12-31 (expected 1096) |
| `days.expected_contract_count` | PASS | coverage 2026-01-01..2028-12-31; contract requires 2026-01-01..2028-12-31 (1,096 days) |
| `days.legacy_coverage_subset` | PASS | 2026-01-01..2028-12-31 contains legacy 2026-12-01..2028-01-31 |
| `days.unique_dates` | PASS | 1096 unique of 1096 |
| `days.contiguous` | PASS | ok |
| `days.epoch_day_consistency` | PASS | epochDay == days since 1970-01-01 |
| `days.weekday_consistency` | PASS | weekdayIso == ISO weekday |
| `days.gregorian_fields` | PASS | gregorian* match date |
| `days.schema_types` | PASS | ok |
| `days.index_ranges` | PASS | ok |
| `days.data_status_values` | PASS | dataStatus in {verified, calculated, review-needed} |
| `days.sunrise_sunset` | PASS | ok |
| `days.festival_flags` | PASS | ok |
| `days.day_segment_mapping` | PASS | 1096 days checked |
| `days.day_segment_format` | PASS | ok |
| `days.day_segment_geometry` | PASS | 8 equal segments from sunrise to sunset |
| `native.script_consistency` | PASS | ok |
| `festivals.unique_ids` | PASS | 76 unique of 76 |
| `festivals.non_empty` | PASS | 76 records |
| `festivals.schema_types` | PASS | ok |
| `festivals.source_referential_integrity` | PASS | ok |
| `festivals.epoch_day_consistency` | PASS | ok |
| `festivals.within_coverage` | PASS | ok |
| `festivals.verification_values` | PASS | verificationStatus values valid |
| `festivals.category_values` | PASS | category values valid |
| `festivals.has_rule_id` | PASS | every festival carries a rule id (contract accuracy rule 1) |
| `festivals.reference_2027_coverage` | PASS | all reference CSV rows present with matching date |
| `festivals.reference_source_urls` | PASS | each 2027 row points at a source whose URL matches the CSV |
| `festivals.sighting_claims_honest` | PASS | ok |
| `festivals.alt_date` | PASS | ok |
| `festivals.native_descriptions` | PASS | ok |
| `festivals.official_holiday_lists` | PASS | every official-list override is reflected |
| `month_starts.match_reference` | PASS | 12 2027 month starts checked |
| `month_starts.reference_available` | PASS | content/reference/malayalam-2027-month-starts.csv |
| `boundaries.year_transitions_present` | PASS | checked 6 boundary dates |
| `boundaries.malayalam_kollavarsham_2027_01_01` | PASS | KV year on 2027-01-01 = 1202 (expected 1202) |
| `boundaries.coverage_exact` | PASS | {'start': '2026-01-01', 'end': '2028-12-31'} |
| `boundaries.era_years` | PASS | 6 era rows checked |
| `anchors.expected_dates` | PASS | 24 anchors checked |
| `sqlite.exists` | PASS | calendar-2027.sqlite |
| `sqlite.tables` | PASS | tables=['day', 'festival', 'metadata', 'source'] |
| `sqlite.row_counts` | PASS | day=1096/1096 festival=76/76 source=47/47 |
| `sqlite.day_consistency` | PASS | 0 mismatched rows |
| `sqlite.metadata` | PASS | dataset_id='malayalam-2027.5' |


# Validation report - gujarati-2027.5

**Result: PASS** (51/51 checks passed)

| Check | Result | Detail |
|---|---|---|
| `dataset.required_keys` | PASS | ok |
| `dataset.verification_label` | PASS | verification='calculated-and-cross-checked' |
| `dataset.timezone` | PASS | timezone='Asia/Kolkata' |
| `dataset.schema_version` | PASS | schemaVersion=1 |
| `dataset.reference_location` | PASS | {'name': 'Ahmedabad', 'lat': 23.0225, 'lon': 72.5714, 'elevationM': 53.0} |
| `dataset.id_format` | PASS | datasetId='gujarati-2027.5' (expected <region>-2027.<revision>) |
| `days.coverage_count` | PASS | 1096 days for 2026-01-01..2028-12-31 (expected 1096) |
| `days.expected_contract_count` | PASS | coverage 2026-01-01..2028-12-31; contract requires 2026-01-01..2028-12-31 (1,096 days) |
| `days.legacy_coverage_subset` | PASS | 2026-01-01..2028-12-31 contains legacy 2026-12-01..2028-01-31 |
| `days.unique_dates` | PASS | 1096 unique of 1096 |
| `days.contiguous` | PASS | ok |
| `days.epoch_day_consistency` | PASS | epochDay == days since 1970-01-01 |
| `days.weekday_consistency` | PASS | weekdayIso == ISO weekday |
| `days.gregorian_fields` | PASS | gregorian* match date |
| `days.schema_types` | PASS | ok |
| `days.index_ranges` | PASS | ok |
| `days.data_status_values` | PASS | dataStatus in {verified, calculated, review-needed} |
| `days.sunrise_sunset` | PASS | ok |
| `days.festival_flags` | PASS | ok |
| `days.day_segment_mapping` | PASS | 1096 days checked |
| `days.day_segment_format` | PASS | ok |
| `days.day_segment_geometry` | PASS | 8 equal segments from sunrise to sunset |
| `native.script_consistency` | PASS | ok |
| `native.gujarati_numerals` | PASS | ok |
| `festivals.unique_ids` | PASS | 93 unique of 93 |
| `festivals.non_empty` | PASS | 93 records |
| `festivals.schema_types` | PASS | ok |
| `festivals.source_referential_integrity` | PASS | ok |
| `festivals.epoch_day_consistency` | PASS | ok |
| `festivals.within_coverage` | PASS | ok |
| `festivals.verification_values` | PASS | verificationStatus values valid |
| `festivals.category_values` | PASS | category values valid |
| `festivals.has_rule_id` | PASS | every festival carries a rule id (contract accuracy rule 1) |
| `festivals.reference_2027_coverage` | PASS | all reference CSV rows present with matching date |
| `festivals.reference_source_urls` | PASS | each 2027 row points at a source whose URL matches the CSV |
| `festivals.sighting_claims_honest` | PASS | ok |
| `festivals.alt_date` | PASS | ok |
| `festivals.native_descriptions` | PASS | ok |
| `festivals.official_holiday_lists` | PASS | every official-list override is reflected |
| `gujarati.month_sequence` | PASS | 38 month starts, 1 Adhika month(s) |
| `gujarati.samvat_rollover` | PASS | ok |
| `boundaries.year_transitions_present` | PASS | checked 6 boundary dates |
| `boundaries.gujarati_samvat_2027_01_01` | PASS | VS year on 2027-01-01 = 2083 (expected 2083) |
| `boundaries.coverage_exact` | PASS | {'start': '2026-01-01', 'end': '2028-12-31'} |
| `boundaries.era_years` | PASS | 5 era rows checked |
| `anchors.expected_dates` | PASS | 28 anchors checked |
| `sqlite.exists` | PASS | calendar-2027.sqlite |
| `sqlite.tables` | PASS | tables=['day', 'festival', 'metadata', 'source'] |
| `sqlite.row_counts` | PASS | day=1096/1096 festival=93/93 source=47/47 |
| `sqlite.day_consistency` | PASS | 0 mismatched rows |
| `sqlite.metadata` | PASS | dataset_id='gujarati-2027.5' |
