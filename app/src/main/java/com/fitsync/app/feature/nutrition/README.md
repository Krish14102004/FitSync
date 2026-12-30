# Nutrition feature

The daily diary supports dated manual entries, serving quantities, protein
estimates per serving, and a total compared with the profile's daily target.
Each saved entry keeps its own food name, serving, and calculated protein
snapshot; editing that record is explicit and never recalculates other entries.
The diary is labeled as logged or estimated intake, not verified consumption.

Owner-scoped favourite-food templates support a default serving and up to six
quantity presets. Quick-add copies the selected favourite's current nutrition
values into a new immutable diary snapshot; changing or deleting a favourite
does not alter past entries. Adjust opens the diary editor with the selected
quantity so it can be changed before saving.

See `architecture.md` and `phases.md` for boundaries and acceptance criteria.
