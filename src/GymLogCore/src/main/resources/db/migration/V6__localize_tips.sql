ALTER TABLE tips
    RENAME COLUMN tip TO tip_legacy;

ALTER TABLE tips
    ADD COLUMN tip_en VARCHAR(500),
    ADD COLUMN tip_ru VARCHAR(500);

UPDATE tips
SET tip_en = tip_legacy,
    tip_ru = CASE tip_legacy
        WHEN 'On average, an adult should drink 2 liters of water per day.'
            THEN 'В среднем взрослому человеку рекомендуется выпивать около 2 литров воды в день.'
        WHEN 'Never skip your warm-up! Spend 5-10 minutes prepping your joints and muscles.'
            THEN 'Не пропускайте разминку. Уделите 5–10 минут подготовке суставов и мышц.'
        WHEN 'Muscles grow during rest. Ensure you get 7-9 hours of sleep each night.'
            THEN 'Мышцы восстанавливаются во время отдыха. Старайтесь спать 7–9 часов.'
        WHEN 'Track your workouts. Seeing your progress over time is the best motivation.'
            THEN 'Записывайте тренировки: так вы сможете видеть прогресс и поддерживать мотивацию.'
        WHEN 'A 20 minute workout is always better than 0 minute workout'
            THEN 'Двадцать минут тренировки лучше, чем ни одной.'
        WHEN 'Feeling sore is normal, but sharp pain is not. Listen to your body and know when to rest.'
            THEN 'Мышечная усталость после тренировки бывает нормальной, но острая боль — повод остановиться и отдохнуть.'
        WHEN 'To build muscle, gradually increase the weight or reps over time (Progressive Overload).'
            THEN 'Чтобы наращивать мышцы, постепенно увеличивайте рабочий вес или количество повторений.'
        WHEN 'Always prioritize proper form over lifting heavier weights to prevent injury.'
            THEN 'Соблюдайте правильную технику: она важнее увеличения веса и помогает избежать травм.'
        ELSE tip_legacy
    END;

ALTER TABLE tips
    ALTER COLUMN tip_en SET NOT NULL,
    ALTER COLUMN tip_ru SET NOT NULL;
