-- Keep the lowest ID for each location name and preserve workout references.
WITH ranked_locations AS (
    SELECT
        id,
        MIN(id) OVER (PARTITION BY LOWER(BTRIM(location))) AS canonical_id
    FROM locations
    WHERE location IS NOT NULL
)
UPDATE workouts AS workout
SET location_id = ranked.canonical_id
FROM ranked_locations AS ranked
WHERE workout.location_id = ranked.id
  AND ranked.id <> ranked.canonical_id;

WITH ranked_locations AS (
    SELECT
        id,
        MIN(id) OVER (PARTITION BY LOWER(BTRIM(location))) AS canonical_id
    FROM locations
    WHERE location IS NOT NULL
)
DELETE FROM locations AS loc
USING ranked_locations AS ranked
WHERE loc.id = ranked.id
  AND ranked.id <> ranked.canonical_id;

CREATE UNIQUE INDEX ux_locations_normalized_name
    ON locations (LOWER(BTRIM(location)));
