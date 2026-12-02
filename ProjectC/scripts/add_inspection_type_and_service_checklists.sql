-- Apply once to existing databases BEFORE starting the backend with the InspectionType change.
-- Safe to run more than once: every insert is guarded by NOT EXISTS.
--
-- 1. Adds inspections.type (inspection | service | completion).
-- 2. Adds the "Service Checklist" and "Job Completion" inspections.
-- 3. Adds their checklists, checklist items and item reasons.

BEGIN;

-- ---------------------------------------------------------------------------
-- 1. inspections.type
-- ---------------------------------------------------------------------------
ALTER TABLE public.inspections
    ADD COLUMN IF NOT EXISTS type character varying(20) NOT NULL DEFAULT 'inspection';

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'inspections_type_check'
          AND conrelid = 'public.inspections'::regclass
    ) THEN
        ALTER TABLE public.inspections
            ADD CONSTRAINT inspections_type_check
            CHECK (type IN ('inspection', 'service', 'completion'));
    END IF;
END $$;

-- ---------------------------------------------------------------------------
-- 2. Inspections
-- ---------------------------------------------------------------------------
INSERT INTO public.inspections (name, type)
SELECT v.name, v.type
FROM (VALUES
    ('Service Checklist', 'service'),
    ('Job Completion',    'completion')
) AS v(name, type)
WHERE NOT EXISTS (
    SELECT 1 FROM public.inspections i WHERE i.name = v.name
);

-- Make sure the type is correct if the rows already existed.
UPDATE public.inspections SET type = 'service'    WHERE name = 'Service Checklist' AND type <> 'service';
UPDATE public.inspections SET type = 'completion' WHERE name = 'Job Completion'    AND type <> 'completion';

-- ---------------------------------------------------------------------------
-- 3. Checklists
-- ---------------------------------------------------------------------------
INSERT INTO public.inspection_checklists (name, status, inspection_id)
SELECT v.checklist, 'active', i.id
FROM (VALUES
    (1, 'Service Checklist', 'Engine Oil Replacement'),
    (2, 'Service Checklist', 'Brake Replacement'),
    (3, 'Service Checklist', 'Car Interior Wash'),
    (4, 'Service Checklist', 'Car Exterior Wash'),
    (5, 'Job Completion',    'Job Completion')
) AS v(ord, inspection, checklist)
JOIN public.inspections i ON i.name = v.inspection
WHERE NOT EXISTS (
    SELECT 1 FROM public.inspection_checklists c
    WHERE c.name = v.checklist AND c.inspection_id = i.id
)
ORDER BY v.ord;

-- ---------------------------------------------------------------------------
-- 4. Checklist items
-- ---------------------------------------------------------------------------
INSERT INTO public.inspection_checklist_items
    (checklist_id, check_name, display_order, is_required, status)
SELECT c.id, v.check_name, v.display_order, true, 'active'
FROM (VALUES
    -- Engine Oil Replacement
    ('Service Checklist', 'Engine Oil Replacement', 1, 'Enter km reading'),
    ('Service Checklist', 'Engine Oil Replacement', 2, 'Oil Level Check Before'),
    ('Service Checklist', 'Engine Oil Replacement', 3, 'Oil Filter Replacement'),
    ('Service Checklist', 'Engine Oil Replacement', 4, 'Air Filter Replacement'),
    ('Service Checklist', 'Engine Oil Replacement', 5, 'Engine Oil Replacement'),
    ('Service Checklist', 'Engine Oil Replacement', 6, 'Oil Level Check After'),
    ('Service Checklist', 'Engine Oil Replacement', 7, 'Oil Tank Bolt Marked'),
    ('Service Checklist', 'Engine Oil Replacement', 8, 'Engine Oil Tight'),

    -- Brake Replacement
    ('Service Checklist', 'Brake Replacement',  1, 'Enter km reading'),
    ('Service Checklist', 'Brake Replacement',  2, 'Brake pads Replacement'),
    ('Service Checklist', 'Brake Replacement',  3, 'Check Caliper'),
    ('Service Checklist', 'Brake Replacement',  4, 'Caliper pistons'),
    ('Service Checklist', 'Brake Replacement',  5, 'Hub Clean'),
    ('Service Checklist', 'Brake Replacement',  6, 'Rotor Cleaning'),
    ('Service Checklist', 'Brake Replacement',  7, 'Rotor Machining'),
    ('Service Checklist', 'Brake Replacement',  8, 'Brake Pads Greased'),
    ('Service Checklist', 'Brake Replacement',  9, 'Brake Pad Shims'),
    ('Service Checklist', 'Brake Replacement', 10, 'Caliper slides greased'),
    ('Service Checklist', 'Brake Replacement', 11, 'Brake Hoses'),
    ('Service Checklist', 'Brake Replacement', 12, 'Brake Fluid Flush'),
    ('Service Checklist', 'Brake Replacement', 13, 'Caliper bolts Marked'),
    ('Service Checklist', 'Brake Replacement', 14, 'Brake Check Test drive'),
    ('Service Checklist', 'Brake Replacement', 15, 'Park Brake Adjustment'),

    -- Car Interior Wash
    ('Service Checklist', 'Car Interior Wash',  1, 'Enter km reading'),
    ('Service Checklist', 'Car Interior Wash',  2, 'Floor mats clean'),
    ('Service Checklist', 'Car Interior Wash',  3, 'Seats Clean'),
    ('Service Checklist', 'Car Interior Wash',  4, 'Carpet Vacuumed'),
    ('Service Checklist', 'Car Interior Wash',  5, 'Dashboard'),
    ('Service Checklist', 'Car Interior Wash',  6, 'Center Console'),
    ('Service Checklist', 'Car Interior Wash',  7, 'Hard Surfaces'),
    ('Service Checklist', 'Car Interior Wash',  8, 'Doors'),
    ('Service Checklist', 'Car Interior Wash',  9, 'Front Windshield'),
    ('Service Checklist', 'Car Interior Wash', 10, 'Rear Windshield'),
    ('Service Checklist', 'Car Interior Wash', 11, 'Rear Boot Cleaning'),
    ('Service Checklist', 'Car Interior Wash', 12, 'Stepney'),

    -- Car Exterior Wash
    ('Service Checklist', 'Car Exterior Wash',  1, 'Inspect Vehicle condition'),
    ('Service Checklist', 'Car Exterior Wash',  2, 'Exterior Pre Wash'),
    ('Service Checklist', 'Car Exterior Wash',  3, 'Clean Glasses'),
    ('Service Checklist', 'Car Exterior Wash',  4, 'Wheel Tires Clean Rinse'),
    ('Service Checklist', 'Car Exterior Wash',  5, 'Clean Rims and brake dust'),
    ('Service Checklist', 'Car Exterior Wash',  6, 'Wheel Arches'),
    ('Service Checklist', 'Car Exterior Wash',  7, 'Clean Dry Mop'),
    ('Service Checklist', 'Car Exterior Wash',  8, 'Air blower'),
    ('Service Checklist', 'Car Exterior Wash',  9, 'Car Wax Finish'),
    ('Service Checklist', 'Car Exterior Wash', 10, 'Tire shine'),
    ('Service Checklist', 'Car Exterior Wash', 11, 'Interior windshield'),
    ('Service Checklist', 'Car Exterior Wash', 12, 'Wiper Cleaning Liquid'),

    -- Job Completion
    ('Job Completion', 'Job Completion', 1, 'Wheel Nuts Torqued'),
    ('Job Completion', 'Job Completion', 2, 'Bolts Marked'),
    ('Job Completion', 'Job Completion', 3, 'items removed during service returned to vehicle'),
    ('Job Completion', 'Job Completion', 4, 'floor mats returned and installed'),
    ('Job Completion', 'Job Completion', 5, 'Test Drive')
) AS v(inspection, checklist, display_order, check_name)
JOIN public.inspections i ON i.name = v.inspection
JOIN public.inspection_checklists c ON c.inspection_id = i.id AND c.name = v.checklist
WHERE NOT EXISTS (
    SELECT 1 FROM public.inspection_checklist_items it
    WHERE it.checklist_id = c.id AND it.check_name = v.check_name
)
ORDER BY c.id, v.display_order;

-- ---------------------------------------------------------------------------
-- 5. Checklist item reasons
-- ---------------------------------------------------------------------------
INSERT INTO public.inspection_checklist_item_reasons
    (checklist_item_id, measurable, reason, units)
SELECT it.id, v.measurable, v.reason, v.units
FROM (VALUES
    ('Engine Oil Replacement', 'Enter km reading',          true,  'km reading',              'km'),
    ('Brake Replacement',      'Enter km reading',          true,  'km reading',              'km'),
    ('Car Interior Wash',      'Enter km reading',          true,  'km reading',              'km'),
    ('Engine Oil Replacement', 'Oil Level Check Before',    false, 'Contaminated engine oil', NULL),
    ('Engine Oil Replacement', 'Oil Level Check Before',    false, 'Low level engine oil',    NULL),
    ('Car Exterior Wash',      'Inspect Vehicle condition', false, 'Dents',                   NULL),
    ('Car Exterior Wash',      'Inspect Vehicle condition', false, 'Scratches',               NULL),
    ('Car Exterior Wash',      'Inspect Vehicle condition', false, 'Paint chips',             NULL),
    ('Car Exterior Wash',      'Inspect Vehicle condition', false, 'Trim damage',             NULL),
    ('Car Exterior Wash',      'Inspect Vehicle condition', false, 'Missing parts',           NULL)
) AS v(checklist, check_name, measurable, reason, units)
JOIN public.inspections i ON i.name = 'Service Checklist'
JOIN public.inspection_checklists c ON c.inspection_id = i.id AND c.name = v.checklist
JOIN public.inspection_checklist_items it ON it.checklist_id = c.id AND it.check_name = v.check_name
WHERE NOT EXISTS (
    SELECT 1 FROM public.inspection_checklist_item_reasons r
    WHERE r.checklist_item_id = it.id AND r.reason = v.reason
)
ORDER BY it.id, v.reason;

COMMIT;
