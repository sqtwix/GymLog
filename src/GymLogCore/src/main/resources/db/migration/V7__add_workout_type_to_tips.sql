ALTER TABLE tips
    ADD COLUMN workout_type_id BIGINT;

ALTER TABLE tips
    ADD CONSTRAINT fk_tips_workout_type
        FOREIGN KEY (workout_type_id)
            REFERENCES types (id)
            ON DELETE SET NULL;

CREATE INDEX idx_tips_workout_type_id
    ON tips (workout_type_id);

ALTER TABLE tips
DROP COLUMN tip_legacy;

-- 1. Переназначить тренировки с повторных типов на тип с минимальным ID
WITH canonical_types AS (
    SELECT
        id,
        MIN(id) OVER (PARTITION BY lower(btrim(type))) AS canonical_id
    FROM types
)
UPDATE workouts AS w
SET type_id = ct.canonical_id
    FROM canonical_types AS ct
WHERE w.type_id = ct.id
  AND ct.id <> ct.canonical_id;


-- 2. Переназначить существующие советы, если они уже связаны
-- с повторными типами
WITH canonical_types AS (
    SELECT
        id,
        MIN(id) OVER (PARTITION BY lower(btrim(type))) AS canonical_id
    FROM types
)
UPDATE tips AS tip
SET workout_type_id = ct.canonical_id
    FROM canonical_types AS ct
WHERE tip.workout_type_id = ct.id
  AND ct.id <> ct.canonical_id;


-- 3. Удалить повторные типы
WITH canonical_types AS (
    SELECT
        id,
        MIN(id) OVER (PARTITION BY lower(btrim(type))) AS canonical_id
    FROM types
)
DELETE FROM types AS t
    USING canonical_types AS ct
WHERE t.id = ct.id
  AND ct.id <> ct.canonical_id;


-- 4. Запретить появление повторов в будущем
CREATE UNIQUE INDEX ux_types_normalized_name
    ON types (lower(btrim(type)));


-- 5. Добавить двуязычные советы для каждого уникального типа
WITH advice(type_name, tip_en, tip_ru) AS (
    VALUES
        ('Strength',
         'Use a weight that lets you keep proper form throughout every repetition.',
         'Подбирайте вес, с которым можете сохранять правильную технику в каждом повторении.'),
        ('Strength',
         'Increase your training load gradually and give your muscles time to recover.',
         'Увеличивайте нагрузку постепенно и давайте мышцам время на восстановление.'),

        ('Fitness',
         'Build a balanced routine that combines strength, endurance, and mobility.',
         'Составьте сбалансированную программу, сочетая силовые упражнения, выносливость и подвижность.'),
        ('Fitness',
         'Choose a pace you can maintain consistently instead of doing too much at once.',
         'Выбирайте темп, которого сможете придерживаться регулярно, вместо чрезмерной нагрузки за раз.'),

        ('Yoga',
         'Focus on steady breathing and move into each pose without forcing your body.',
         'Сосредоточьтесь на ровном дыхании и принимайте позы без чрезмерного напряжения.'),
        ('Yoga',
         'Regular short sessions can improve flexibility and balance over time.',
         'Регулярные короткие занятия со временем помогают развивать гибкость и равновесие.'),

        ('Cardio',
         'Start at a comfortable intensity and increase duration or pace gradually.',
         'Начинайте с комфортной интенсивности и постепенно увеличивайте длительность или темп.'),
        ('Cardio',
         'A few minutes of warm-up can help prepare your body for a cardio session.',
         'Несколько минут разминки помогут подготовить организм к кардиотренировке.'),

        ('Stretching',
         'Stretch smoothly and stop if you feel sharp pain.',
         'Выполняйте растяжку плавно и остановитесь, если почувствуете острую боль.'),
        ('Stretching',
         'Breathe calmly and avoid bouncing while holding a stretch.',
         'Дышите спокойно и не пружиньте, удерживая положение при растяжке.'),

        ('Jogging',
         'Keep an easy pace at the beginning and increase your distance gradually.',
         'В начале бегите в комфортном темпе и постепенно увеличивайте дистанцию.'),
        ('Jogging',
         'Wear comfortable running shoes and leave time for recovery between demanding runs.',
         'Бегайте в удобной обуви и оставляйте время на восстановление между интенсивными пробежками.')
)
INSERT INTO tips (tip_en, tip_ru, workout_type_id)
SELECT a.tip_en, a.tip_ru, t.id
FROM advice AS a
         JOIN types AS t
              ON lower(btrim(t.type)) = lower(btrim(a.type_name));


-- 6. Добавить общие советы: NULL в workout_type_id означает общий совет
INSERT INTO tips (tip_en, tip_ru, workout_type_id)
VALUES
    (
        'Drink water regularly throughout the day and around your workouts.',
        'Регулярно пейте воду в течение дня и во время тренировок.',
        NULL
    ),
    (
        'Rest and sleep are important parts of recovery and progress.',
        'Отдых и сон — важная часть восстановления и прогресса.',
        NULL
    ),
    (
        'Consistency matters more than an occasional very intense workout.',
        'Регулярность важнее редких тренировок с чрезмерной нагрузкой.',
        NULL
    );