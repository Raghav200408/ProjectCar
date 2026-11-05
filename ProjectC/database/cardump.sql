--
-- PostgreSQL database dump
--

\restrict fd5WVz3X5wfiNK1VHyhZAxzRoxrnUadu7uk70Lrp52aKUD9naO8Fyh89xSW2lZW

-- Dumped from database version 18.4
-- Dumped by pg_dump version 18.4

-- Started on 2026-11-05 11:57:58

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 236 (class 1259 OID 48828)
-- Name: booking_assignments; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.booking_assignments (
    id bigint NOT NULL,
    booking_id bigint NOT NULL,
    technician_profile_id bigint NOT NULL,
    assigned_by_manager_id bigint NOT NULL,
    assigned_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    status character varying(20) DEFAULT 'assigned'::character varying NOT NULL,
    notes text,
    started_at timestamp with time zone,
    completed_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT booking_assignments_dates_valid CHECK (((completed_at IS NULL) OR (started_at IS NULL) OR (completed_at >= started_at))),
    CONSTRAINT booking_assignments_status_check CHECK (((status)::text = ANY ((ARRAY['assigned'::character varying, 'accepted'::character varying, 'rejected'::character varying, 'in_progress'::character varying, 'completed'::character varying, 'cancelled'::character varying])::text[])))
);


ALTER TABLE public.booking_assignments OWNER TO postgres;

--
-- TOC entry 235 (class 1259 OID 48827)
-- Name: booking_assignments_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.booking_assignments ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.booking_assignments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 244 (class 1259 OID 48979)
-- Name: booking_inspection_results; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.booking_inspection_results (
    id bigint NOT NULL,
    booking_inspection_id bigint NOT NULL,
    checklist_item_id bigint NOT NULL,
    result character varying(30) DEFAULT 'not_checked'::character varying NOT NULL,
    technician_notes text,
    measurement_value numeric(12,3),
    measurement_unit character varying(30),
    checked_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT booking_inspection_results_measurement_unit_not_empty CHECK (((measurement_unit IS NULL) OR (btrim((measurement_unit)::text) <> ''::text))),
    CONSTRAINT booking_inspection_results_measurement_valid CHECK (((measurement_value IS NULL) OR (measurement_unit IS NOT NULL))),
    CONSTRAINT booking_inspection_results_result_check CHECK (((result)::text = ANY ((ARRAY['not_checked'::character varying, 'good'::character varying, 'attention_required'::character varying, 'critical'::character varying, 'not_applicable'::character varying])::text[])))
);


ALTER TABLE public.booking_inspection_results OWNER TO postgres;

--
-- TOC entry 243 (class 1259 OID 48978)
-- Name: booking_inspection_results_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.booking_inspection_results ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.booking_inspection_results_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 242 (class 1259 OID 48938)
-- Name: booking_inspections; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.booking_inspections (
    id bigint NOT NULL,
    booking_id bigint NOT NULL,
    checklist_id bigint NOT NULL,
    technician_profile_id bigint NOT NULL,
    status character varying(20) DEFAULT 'pending'::character varying NOT NULL,
    overall_notes text,
    started_at timestamp with time zone,
    completed_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT booking_inspections_dates_valid CHECK (((completed_at IS NULL) OR (started_at IS NULL) OR (completed_at >= started_at))),
    CONSTRAINT booking_inspections_status_check CHECK (((status)::text = ANY ((ARRAY['pending'::character varying, 'in_progress'::character varying, 'completed'::character varying])::text[]))),
    CONSTRAINT booking_inspections_status_dates_valid CHECK ((((status)::text <> 'completed'::text) OR (completed_at IS NOT NULL)))
);


ALTER TABLE public.booking_inspections OWNER TO postgres;

--
-- TOC entry 241 (class 1259 OID 48937)
-- Name: booking_inspections_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.booking_inspections ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.booking_inspections_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 230 (class 1259 OID 48726)
-- Name: bookings; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.bookings (
    id bigint NOT NULL,
    booking_reference character varying(30) NOT NULL,
    customer_id bigint NOT NULL,
    vehicle_id bigint NOT NULL,
    service_catalog_id bigint,
    preferred_date date NOT NULL,
    preferred_time character varying(20) NOT NULL,
    scheduled_at timestamp with time zone,
    preferred_contact_method character varying(20) NOT NULL,
    customer_notes text,
    manager_notes text,
    booking_price numeric(12,2),
    currency character(3) DEFAULT 'INR'::bpchar NOT NULL,
    status character varying(20) DEFAULT 'requested'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    cancelled_at timestamp with time zone,
    completed_at timestamp with time zone,
    service_id bigint,
    previous_scheduled_at timestamp(6) with time zone,
    reschedule_reason text,
    rescheduled_at timestamp(6) with time zone,
    CONSTRAINT bookings_completion_cancellation_valid CHECK (((completed_at IS NULL) OR (cancelled_at IS NULL))),
    CONSTRAINT bookings_currency_valid CHECK ((currency ~ '^[A-Z]{3}$'::text)),
    CONSTRAINT bookings_preferred_contact_method_check CHECK (((preferred_contact_method)::text = ANY ((ARRAY['phone'::character varying, 'sms'::character varying, 'email'::character varying])::text[]))),
    CONSTRAINT bookings_preferred_time_check CHECK (((preferred_time)::text = ANY ((ARRAY['morning'::character varying, 'afternoon'::character varying, 'no_preference'::character varying])::text[]))),
    CONSTRAINT bookings_price_valid CHECK (((booking_price IS NULL) OR (booking_price >= (0)::numeric))),
    CONSTRAINT bookings_status_check CHECK (((status)::text = ANY ((ARRAY['requested'::character varying, 'confirmed'::character varying, 'assigned'::character varying, 'in_progress'::character varying, 'completed'::character varying, 'cancelled'::character varying, 'rejected'::character varying])::text[])))
);


ALTER TABLE public.bookings OWNER TO postgres;

--
-- TOC entry 229 (class 1259 OID 48725)
-- Name: bookings_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.bookings ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.bookings_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 240 (class 1259 OID 48904)
-- Name: inspection_checklist_items; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.inspection_checklist_items (
    id bigint NOT NULL,
    checklist_id bigint NOT NULL,
    area character varying(150) NOT NULL,
    check_name character varying(200) NOT NULL,
    description text,
    display_order integer DEFAULT 1 NOT NULL,
    is_required boolean DEFAULT true NOT NULL,
    status character varying(20) DEFAULT 'active'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT inspection_checklist_items_area_not_empty CHECK ((btrim((area)::text) <> ''::text)),
    CONSTRAINT inspection_checklist_items_name_not_empty CHECK ((btrim((check_name)::text) <> ''::text)),
    CONSTRAINT inspection_checklist_items_order_valid CHECK ((display_order > 0)),
    CONSTRAINT inspection_checklist_items_status_check CHECK (((status)::text = ANY ((ARRAY['active'::character varying, 'inactive'::character varying])::text[])))
);


ALTER TABLE public.inspection_checklist_items OWNER TO postgres;

--
-- TOC entry 239 (class 1259 OID 48903)
-- Name: inspection_checklist_items_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.inspection_checklist_items ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.inspection_checklist_items_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 238 (class 1259 OID 48885)
-- Name: inspection_checklists; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.inspection_checklists (
    id bigint NOT NULL,
    name character varying(150) NOT NULL,
    description text,
    status character varying(20) DEFAULT 'active'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    service_catalog_id bigint NOT NULL,
    CONSTRAINT inspection_checklists_name_not_empty CHECK ((btrim((name)::text) <> ''::text)),
    CONSTRAINT inspection_checklists_status_check CHECK (((status)::text = ANY ((ARRAY['active'::character varying, 'inactive'::character varying])::text[])))
);


ALTER TABLE public.inspection_checklists OWNER TO postgres;

--
-- TOC entry 237 (class 1259 OID 48884)
-- Name: inspection_checklists_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.inspection_checklists ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.inspection_checklists_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 246 (class 1259 OID 49015)
-- Name: inspection_evidence; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.inspection_evidence (
    id bigint NOT NULL,
    inspection_result_id bigint NOT NULL,
    file_url text NOT NULL,
    file_type character varying(20) NOT NULL,
    caption text,
    uploaded_by bigint NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT inspection_evidence_file_type_check CHECK (((file_type)::text = ANY ((ARRAY['image'::character varying, 'video'::character varying])::text[]))),
    CONSTRAINT inspection_evidence_file_url_not_empty CHECK ((btrim(file_url) <> ''::text))
);


ALTER TABLE public.inspection_evidence OWNER TO postgres;

--
-- TOC entry 245 (class 1259 OID 49014)
-- Name: inspection_evidence_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.inspection_evidence ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.inspection_evidence_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 234 (class 1259 OID 48805)
-- Name: manager_profiles; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.manager_profiles (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    employee_code character varying(50) NOT NULL,
    designation character varying(100),
    department character varying(100),
    joining_date date,
    CONSTRAINT manager_profiles_employee_code_not_empty CHECK ((btrim((employee_code)::text) <> ''::text))
);


ALTER TABLE public.manager_profiles OWNER TO postgres;

--
-- TOC entry 233 (class 1259 OID 48804)
-- Name: manager_profiles_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.manager_profiles ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.manager_profiles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 220 (class 1259 OID 48597)
-- Name: roles; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.roles (
    id bigint NOT NULL,
    name character varying(50) NOT NULL,
    description text,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


ALTER TABLE public.roles OWNER TO postgres;

--
-- TOC entry 219 (class 1259 OID 48596)
-- Name: roles_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.roles ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.roles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 226 (class 1259 OID 48673)
-- Name: service_catalogs; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.service_catalogs (
    id bigint NOT NULL,
    name character varying(150) NOT NULL,
    description text,
    package_price numeric(12,2),
    currency character(3) DEFAULT 'INR'::bpchar NOT NULL,
    estimated_duration_minutes integer,
    status character varying(20) DEFAULT 'active'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    deleted_at timestamp with time zone,
    CONSTRAINT service_catalogs_currency_valid CHECK ((currency ~ '^[A-Z]{3}$'::text)),
    CONSTRAINT service_catalogs_duration_valid CHECK (((estimated_duration_minutes IS NULL) OR (estimated_duration_minutes > 0))),
    CONSTRAINT service_catalogs_name_not_empty CHECK ((btrim((name)::text) <> ''::text)),
    CONSTRAINT service_catalogs_price_valid CHECK (((package_price IS NULL) OR (package_price >= (0)::numeric))),
    CONSTRAINT service_catalogs_status_check CHECK (((status)::text = ANY ((ARRAY['active'::character varying, 'inactive'::character varying])::text[])))
);


ALTER TABLE public.service_catalogs OWNER TO postgres;

--
-- TOC entry 225 (class 1259 OID 48672)
-- Name: service_catalogs_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.service_catalogs ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.service_catalogs_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 228 (class 1259 OID 48698)
-- Name: services; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.services (
    id bigint NOT NULL,
    service_catalog_id bigint NOT NULL,
    name character varying(150) NOT NULL,
    description text,
    estimated_duration_minutes integer,
    status character varying(20) DEFAULT 'active'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    deleted_at timestamp with time zone,
    is_individually_bookable boolean DEFAULT false NOT NULL,
    individual_price numeric(12,2),
    CONSTRAINT services_duration_valid CHECK (((estimated_duration_minutes IS NULL) OR (estimated_duration_minutes > 0))),
    CONSTRAINT services_individual_price_valid CHECK (((individual_price IS NULL) OR (individual_price >= (0)::numeric))),
    CONSTRAINT services_name_not_empty CHECK ((btrim((name)::text) <> ''::text)),
    CONSTRAINT services_status_check CHECK (((status)::text = ANY ((ARRAY['active'::character varying, 'inactive'::character varying])::text[])))
);


ALTER TABLE public.services OWNER TO postgres;

--
-- TOC entry 227 (class 1259 OID 48697)
-- Name: services_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.services ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.services_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 232 (class 1259 OID 48777)
-- Name: technician_profiles; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.technician_profiles (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    employee_code character varying(50) NOT NULL,
    specialization character varying(150),
    experience_years smallint,
    joining_date date,
    availability_status character varying(20) DEFAULT 'available'::character varying NOT NULL,
    CONSTRAINT technician_profiles_availability_status_check CHECK (((availability_status)::text = ANY ((ARRAY['available'::character varying, 'unavailable'::character varying, 'on_leave'::character varying])::text[]))),
    CONSTRAINT technician_profiles_employee_code_not_empty CHECK ((btrim((employee_code)::text) <> ''::text)),
    CONSTRAINT technician_profiles_experience_valid CHECK (((experience_years IS NULL) OR (experience_years >= 0)))
);


ALTER TABLE public.technician_profiles OWNER TO postgres;

--
-- TOC entry 231 (class 1259 OID 48776)
-- Name: technician_profiles_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.technician_profiles ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.technician_profiles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 222 (class 1259 OID 48613)
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.users (
    id bigint NOT NULL,
    role_id bigint NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100),
    email character varying(320) NOT NULL,
    phone character varying(20),
    password text NOT NULL,
    status character varying(20) DEFAULT 'active'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    deleted_at timestamp with time zone,
    CONSTRAINT users_status_check CHECK (((status)::text = ANY ((ARRAY['active'::character varying, 'inactive'::character varying, 'suspended'::character varying])::text[])))
);


ALTER TABLE public.users OWNER TO postgres;

--
-- TOC entry 221 (class 1259 OID 48612)
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.users ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 224 (class 1259 OID 48642)
-- Name: vehicles; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.vehicles (
    id bigint NOT NULL,
    customer_id bigint NOT NULL,
    registration_number character varying(30),
    registration_region character varying(50),
    make character varying(100) NOT NULL,
    model character varying(100) NOT NULL,
    manufacturing_year smallint NOT NULL,
    series character varying(100),
    variant character varying(100),
    colour character varying(50),
    status character varying(20) DEFAULT 'active'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    deleted_at timestamp with time zone,
    CONSTRAINT vehicles_make_not_empty CHECK ((btrim((make)::text) <> ''::text)),
    CONSTRAINT vehicles_model_not_empty CHECK ((btrim((model)::text) <> ''::text)),
    CONSTRAINT vehicles_status_check CHECK (((status)::text = ANY ((ARRAY['active'::character varying, 'inactive'::character varying])::text[]))),
    CONSTRAINT vehicles_year_valid CHECK (((manufacturing_year >= 1900) AND (manufacturing_year <= 2200)))
);


ALTER TABLE public.vehicles OWNER TO postgres;

--
-- TOC entry 223 (class 1259 OID 48641)
-- Name: vehicles_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.vehicles ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.vehicles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 248 (class 1259 OID 50600)
-- Name: workshop_job_events; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.workshop_job_events (
    id bigint NOT NULL,
    actor_name character varying(320),
    actor_user_id bigint,
    new_stage character varying(30),
    notes text,
    occurred_at timestamp(6) with time zone NOT NULL,
    previous_stage character varying(30),
    type character varying(40) NOT NULL,
    job_id bigint NOT NULL
);


ALTER TABLE public.workshop_job_events OWNER TO postgres;

--
-- TOC entry 247 (class 1259 OID 50599)
-- Name: workshop_job_events_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.workshop_job_events ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.workshop_job_events_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 250 (class 1259 OID 50612)
-- Name: workshop_jobs; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.workshop_jobs (
    id bigint NOT NULL,
    cancelled_at timestamp(6) with time zone,
    checked_in_at timestamp(6) with time zone,
    created_at timestamp(6) with time zone NOT NULL,
    delivered_at timestamp(6) with time zone,
    notes text,
    promised_at timestamp(6) with time zone,
    reference character varying(40) NOT NULL,
    stage character varying(30) NOT NULL,
    stage_entered_at timestamp(6) with time zone NOT NULL,
    status character varying(20) NOT NULL,
    updated_at timestamp(6) with time zone NOT NULL,
    version bigint,
    booking_id bigint NOT NULL,
    technician_profile_id bigint
);


ALTER TABLE public.workshop_jobs OWNER TO postgres;

--
-- TOC entry 249 (class 1259 OID 50611)
-- Name: workshop_jobs_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.workshop_jobs ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.workshop_jobs_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 5291 (class 0 OID 48828)
-- Dependencies: 236
-- Data for Name: booking_assignments; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.booking_assignments (id, booking_id, technician_profile_id, assigned_by_manager_id, assigned_at, status, notes, started_at, completed_at, created_at, updated_at) FROM stdin;
1	1	1	1	2026-10-29 11:41:47.192615+05:30	in_progress	Technician started the Postman test booking	2026-11-05 09:05:00+05:30	\N	2026-10-29 11:41:47.192615+05:30	2026-10-29 11:43:50.835464+05:30
2	2	2	2	2026-11-04 11:53:16.53968+05:30	assigned	\N	\N	\N	2026-11-04 11:53:16.53968+05:30	2026-11-04 11:53:16.53968+05:30
\.


--
-- TOC entry 5299 (class 0 OID 48979)
-- Dependencies: 244
-- Data for Name: booking_inspection_results; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.booking_inspection_results (id, booking_inspection_id, checklist_item_id, result, technician_notes, measurement_value, measurement_unit, checked_at, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5297 (class 0 OID 48938)
-- Dependencies: 242
-- Data for Name: booking_inspections; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.booking_inspections (id, booking_id, checklist_id, technician_profile_id, status, overall_notes, started_at, completed_at, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5285 (class 0 OID 48726)
-- Dependencies: 230
-- Data for Name: bookings; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.bookings (id, booking_reference, customer_id, vehicle_id, service_catalog_id, preferred_date, preferred_time, scheduled_at, preferred_contact_method, customer_notes, manager_notes, booking_price, currency, status, created_at, updated_at, cancelled_at, completed_at, service_id, previous_scheduled_at, reschedule_reason, rescheduled_at) FROM stdin;
1	BK-20261029114138-789509	1	1	1	2026-11-05	morning	2026-11-05 09:00:00+05:30	email	Postman booking endpoint test	Booking assigned to test technician	149.99	AUD	in_progress	2026-10-29 11:41:39.03448+05:30	2026-10-29 11:43:50.833457+05:30	\N	\N	\N	\N	\N	\N
2	BK-20261101120556-925270	4	2	1	2026-11-01	morning	\N	phone	\N	\N	5499.00	INR	assigned	2026-11-01 12:05:56.350992+05:30	2026-11-04 11:53:16.621991+05:30	\N	\N	\N	\N	\N	\N
\.


--
-- TOC entry 5295 (class 0 OID 48904)
-- Dependencies: 240
-- Data for Name: inspection_checklist_items; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.inspection_checklist_items (id, checklist_id, area, check_name, description, display_order, is_required, status, created_at, updated_at) FROM stdin;
1	5	Shock absorber test	Front Left Shock	Record Test Lane shock reading.	1	t	active	2026-11-05 11:51:20.725325+05:30	2026-11-05 11:51:20.725325+05:30
2	5	Shock absorber test	Front Right Shock	Record Test Lane shock reading.	2	t	active	2026-11-05 11:51:20.725325+05:30	2026-11-05 11:51:20.725325+05:30
3	5	Shock absorber test	Rear Left Shock	Record Test Lane shock reading.	3	t	active	2026-11-05 11:51:20.725325+05:30	2026-11-05 11:51:20.725325+05:30
4	5	Shock absorber test	Rear Right Shock	Record Test Lane shock reading.	4	t	active	2026-11-05 11:51:20.725325+05:30	2026-11-05 11:51:20.725325+05:30
5	5	Shock absorber test	Front Axle Balance	Record front axle balance reading.	5	t	active	2026-11-05 11:51:20.725325+05:30	2026-11-05 11:51:20.725325+05:30
6	5	Shock absorber test	Rear Axle Balance	Record rear axle balance reading.	6	t	active	2026-11-05 11:51:20.725325+05:30	2026-11-05 11:51:20.725325+05:30
7	5	Shock absorber test	Test Lane Report Attached	Confirm whether the Test Lane report is attached.	7	t	active	2026-11-05 11:51:20.725325+05:30	2026-11-05 11:51:20.725325+05:30
8	5	Shock absorber test	Alternative Test Used	Enter the alternative test when Test Lane is unavailable.	8	f	active	2026-11-05 11:51:20.725325+05:30	2026-11-05 11:51:20.725325+05:30
\.


--
-- TOC entry 5293 (class 0 OID 48885)
-- Dependencies: 238
-- Data for Name: inspection_checklists; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.inspection_checklists (id, name, description, status, created_at, updated_at, service_catalog_id) FROM stdin;
5	Shock Absorber & Brake Test	Test Lane inspection for shock absorbers, axle balance and braking.	active	2026-11-05 11:50:26.499703+05:30	2026-11-05 11:50:26.499703+05:30	1
\.


--
-- TOC entry 5301 (class 0 OID 49015)
-- Dependencies: 246
-- Data for Name: inspection_evidence; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.inspection_evidence (id, inspection_result_id, file_url, file_type, caption, uploaded_by, created_at) FROM stdin;
\.


--
-- TOC entry 5289 (class 0 OID 48805)
-- Dependencies: 234
-- Data for Name: manager_profiles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.manager_profiles (id, user_id, employee_code, designation, department, joining_date) FROM stdin;
1	2	MGR-TEST-20261029	Workshop Manager	Operations	2026-10-29
2	5	MGR001	Workshop Manager	Operations	2026-11-01
\.


--
-- TOC entry 5275 (class 0 OID 48597)
-- Dependencies: 220
-- Data for Name: roles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.roles (id, name, description, created_at, updated_at) FROM stdin;
1	customer	Customer using the services	2026-10-27 10:33:23.857698+05:30	2026-10-27 10:33:23.857698+05:30
2	technician	Technician responsible for service work	2026-10-27 10:33:23.857698+05:30	2026-10-27 10:33:23.857698+05:30
3	manager	Manager responsible for managing operations	2026-10-27 10:33:23.857698+05:30	2026-10-27 10:33:23.857698+05:30
\.


--
-- TOC entry 5281 (class 0 OID 48673)
-- Dependencies: 226
-- Data for Name: service_catalogs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.service_catalogs (id, name, description, package_price, currency, estimated_duration_minutes, status, created_at, updated_at, deleted_at) FROM stdin;
1	Standard Vehicle Maintenance Package	Complete preventive maintenance package covering engine oil, filters, brakes, tyres, battery and essential fluid checks.	5499.00	INR	180	active	2026-10-29 11:41:30.134026+05:30	2026-11-01 12:00:50.286624+05:30	\N
\.


--
-- TOC entry 5283 (class 0 OID 48698)
-- Dependencies: 228
-- Data for Name: services; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.services (id, service_catalog_id, name, description, estimated_duration_minutes, status, created_at, updated_at, deleted_at, is_individually_bookable, individual_price) FROM stdin;
2	1	Brake System Inspection	Inspect front and rear brake pads, discs, drums, hoses, fluid condition and braking performance.	40	active	2026-11-01 12:00:50.286624+05:30	2026-11-01 12:00:50.286624+05:30	\N	t	999.00
3	1	Tyre and Wheel Inspection	Check tyre pressure, tread depth, uneven wear, wheel condition and alignment indicators.	30	active	2026-11-01 12:00:50.286624+05:30	2026-11-01 12:00:50.286624+05:30	\N	t	699.00
4	1	Battery Health Check	Test battery voltage, charging performance, terminals and overall battery health.	20	active	2026-11-01 12:00:50.286624+05:30	2026-11-01 12:00:50.286624+05:30	\N	t	499.00
5	1	Fluid Level Inspection and Top-Up	Inspect coolant, brake fluid, power-steering fluid, transmission fluid and windscreen washer fluid.	25	active	2026-11-01 12:00:50.286624+05:30	2026-11-01 12:00:50.286624+05:30	\N	t	599.00
6	1	Air Filter Inspection	Inspect the engine air filter and recommend cleaning or replacement when necessary.	15	active	2026-11-01 12:00:50.286624+05:30	2026-11-01 12:00:50.286624+05:30	\N	t	399.00
7	1	Complete Vehicle Safety Inspection	Inspect steering, suspension, lights, belts, hoses, underbody and other essential safety components.	60	active	2026-11-01 12:00:50.286624+05:30	2026-11-01 12:00:50.286624+05:30	\N	t	1299.00
1	1	Engine Oil and Oil Filter Replacement	Drain old engine oil, replace the oil filter and refill with manufacturer-recommended engine oil.	45	active	2026-11-01 12:00:50.286624+05:30	2026-11-01 12:53:07.475676+05:30	\N	t	2499.00
\.


--
-- TOC entry 5287 (class 0 OID 48777)
-- Dependencies: 232
-- Data for Name: technician_profiles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.technician_profiles (id, user_id, employee_code, specialization, experience_years, joining_date, availability_status) FROM stdin;
1	3	TECH-TEST-20261029	Suspension and brakes	5	2026-10-29	available
2	6	TECH001	Suspension, brakes and steering	5	2026-11-04	available
\.


--
-- TOC entry 5277 (class 0 OID 48613)
-- Dependencies: 222
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (id, role_id, first_name, last_name, email, phone, password, status, created_at, updated_at, deleted_at) FROM stdin;
1	1	Postman	Customer	postman.customer.20261029@example.com	9000000001	$2a$12$ofmurqTBqvJwhtW4vJgKDuCNaQ5c4z9gtfCJ8wwh0abZvefVID5fC	active	2026-10-29 11:40:53.621451+05:30	2026-10-29 11:40:53.621451+05:30	\N
2	3	Postman	Manager	postman.manager.20261029@example.com	9000000002	$2a$12$mzsc4469EOb7vnoBeKqLe.sRWqOblKEhZDoFJI4GmLdK.TFnBzjfC	active	2026-10-29 11:41:06.596897+05:30	2026-10-29 11:41:06.596897+05:30	\N
3	2	Postman	Technician	postman.technician.20261029@example.com	9000000003	$2a$12$xOB1Hx7I4e1k9YvZ65TpZe.NCgb5x/l62daecdlDEWXwhEeyeTdMq	active	2026-10-29 11:41:14.985177+05:30	2026-10-29 11:41:14.985177+05:30	\N
5	3	Charan	Vamshi	manager@autocare.com	9876543210	$2a$12$WL.9oey5cCZw0QtE3/fmDOBIkWerTWJpLgRw0hnn9O/VnZADaLFMO	active	2026-11-01 11:51:26.67626+05:30	2026-11-01 11:51:26.67626+05:30	\N
4	1	charan	vamshi	charanvamshi@gmail.com	6309486451	$2a$12$8JXyAGOsYvIwYGnnNIeGZe.QYE26ijOO5ndihH2ZknD6.uCKhHzG2	active	2026-10-30 12:12:29.697961+05:30	2026-11-01 12:19:46.578924+05:30	\N
6	2	technician	1	technicain@autocare.com	9876543211	$2a$12$zw6uJLkPE6AXB5EkSVoMhua9wYlvngupI/c5eS4d0wP4GBd3UMbMC	active	2026-11-04 09:58:03.180448+05:30	2026-11-04 09:58:03.180448+05:30	\N
\.


--
-- TOC entry 5279 (class 0 OID 48642)
-- Dependencies: 224
-- Data for Name: vehicles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.vehicles (id, customer_id, registration_number, registration_region, make, model, manufacturing_year, series, variant, colour, status, created_at, updated_at, deleted_at) FROM stdin;
1	1	POSTMAN-TEST-01	SA	Toyota	Corolla	2022	E210	Ascent Sport	White	active	2026-10-29 11:41:22.991976+05:30	2026-10-29 11:41:22.991976+05:30	\N
2	4	TS 07 X 7908	Telanagana	Toyota	Innova	2020	NA	Top Model	White	active	2026-11-01 12:04:55.478042+05:30	2026-11-01 12:04:55.478042+05:30	\N
\.


--
-- TOC entry 5303 (class 0 OID 50600)
-- Dependencies: 248
-- Data for Name: workshop_job_events; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.workshop_job_events (id, actor_name, actor_user_id, new_stage, notes, occurred_at, previous_stage, type, job_id) FROM stdin;
\.


--
-- TOC entry 5305 (class 0 OID 50612)
-- Dependencies: 250
-- Data for Name: workshop_jobs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.workshop_jobs (id, cancelled_at, checked_in_at, created_at, delivered_at, notes, promised_at, reference, stage, stage_entered_at, status, updated_at, version, booking_id, technician_profile_id) FROM stdin;
\.


--
-- TOC entry 5311 (class 0 OID 0)
-- Dependencies: 235
-- Name: booking_assignments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.booking_assignments_id_seq', 2, true);


--
-- TOC entry 5312 (class 0 OID 0)
-- Dependencies: 243
-- Name: booking_inspection_results_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.booking_inspection_results_id_seq', 1, false);


--
-- TOC entry 5313 (class 0 OID 0)
-- Dependencies: 241
-- Name: booking_inspections_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.booking_inspections_id_seq', 1, false);


--
-- TOC entry 5314 (class 0 OID 0)
-- Dependencies: 229
-- Name: bookings_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.bookings_id_seq', 2, true);


--
-- TOC entry 5315 (class 0 OID 0)
-- Dependencies: 239
-- Name: inspection_checklist_items_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.inspection_checklist_items_id_seq', 106, true);


--
-- TOC entry 5316 (class 0 OID 0)
-- Dependencies: 237
-- Name: inspection_checklists_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.inspection_checklists_id_seq', 12, true);


--
-- TOC entry 5317 (class 0 OID 0)
-- Dependencies: 245
-- Name: inspection_evidence_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.inspection_evidence_id_seq', 1, false);


--
-- TOC entry 5318 (class 0 OID 0)
-- Dependencies: 233
-- Name: manager_profiles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.manager_profiles_id_seq', 2, true);


--
-- TOC entry 5319 (class 0 OID 0)
-- Dependencies: 219
-- Name: roles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.roles_id_seq', 3, true);


--
-- TOC entry 5320 (class 0 OID 0)
-- Dependencies: 225
-- Name: service_catalogs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.service_catalogs_id_seq', 1, true);


--
-- TOC entry 5321 (class 0 OID 0)
-- Dependencies: 227
-- Name: services_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.services_id_seq', 7, true);


--
-- TOC entry 5322 (class 0 OID 0)
-- Dependencies: 231
-- Name: technician_profiles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.technician_profiles_id_seq', 2, true);


--
-- TOC entry 5323 (class 0 OID 0)
-- Dependencies: 221
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.users_id_seq', 6, true);


--
-- TOC entry 5324 (class 0 OID 0)
-- Dependencies: 223
-- Name: vehicles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.vehicles_id_seq', 2, true);


--
-- TOC entry 5325 (class 0 OID 0)
-- Dependencies: 247
-- Name: workshop_job_events_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.workshop_job_events_id_seq', 1, false);


--
-- TOC entry 5326 (class 0 OID 0)
-- Dependencies: 249
-- Name: workshop_jobs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.workshop_jobs_id_seq', 1, false);


--
-- TOC entry 5059 (class 2606 OID 48850)
-- Name: booking_assignments booking_assignments_booking_technician_unique; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_booking_technician_unique UNIQUE (booking_id, technician_profile_id);


--
-- TOC entry 5062 (class 2606 OID 48848)
-- Name: booking_assignments booking_assignments_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_pkey PRIMARY KEY (id);


--
-- TOC entry 5084 (class 2606 OID 50529)
-- Name: booking_inspection_results booking_inspection_results_inspection_item_unique; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspection_results
    ADD CONSTRAINT booking_inspection_results_inspection_item_unique UNIQUE (booking_inspection_id, checklist_item_id);


--
-- TOC entry 5086 (class 2606 OID 48999)
-- Name: booking_inspection_results booking_inspection_results_item_unique; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspection_results
    ADD CONSTRAINT booking_inspection_results_item_unique UNIQUE (booking_inspection_id, checklist_item_id);


--
-- TOC entry 5088 (class 2606 OID 48997)
-- Name: booking_inspection_results booking_inspection_results_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspection_results
    ADD CONSTRAINT booking_inspection_results_pkey PRIMARY KEY (id);


--
-- TOC entry 5077 (class 2606 OID 48957)
-- Name: booking_inspections booking_inspections_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_pkey PRIMARY KEY (id);


--
-- TOC entry 5036 (class 2606 OID 48756)
-- Name: bookings bookings_booking_reference_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_booking_reference_key UNIQUE (booking_reference);


--
-- TOC entry 5039 (class 2606 OID 48754)
-- Name: bookings bookings_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_pkey PRIMARY KEY (id);


--
-- TOC entry 5070 (class 2606 OID 48928)
-- Name: inspection_checklist_items inspection_checklist_items_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklist_items
    ADD CONSTRAINT inspection_checklist_items_pkey PRIMARY KEY (id);


--
-- TOC entry 5067 (class 2606 OID 48901)
-- Name: inspection_checklists inspection_checklists_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklists
    ADD CONSTRAINT inspection_checklists_pkey PRIMARY KEY (id);


--
-- TOC entry 5092 (class 2606 OID 49030)
-- Name: inspection_evidence inspection_evidence_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_evidence
    ADD CONSTRAINT inspection_evidence_pkey PRIMARY KEY (id);


--
-- TOC entry 5052 (class 2606 OID 48821)
-- Name: manager_profiles manager_profiles_employee_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_employee_code_key UNIQUE (employee_code);


--
-- TOC entry 5054 (class 2606 OID 48817)
-- Name: manager_profiles manager_profiles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_pkey PRIMARY KEY (id);


--
-- TOC entry 5056 (class 2606 OID 48819)
-- Name: manager_profiles manager_profiles_user_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_user_id_key UNIQUE (user_id);


--
-- TOC entry 5012 (class 2606 OID 48611)
-- Name: roles roles_name_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_name_key UNIQUE (name);


--
-- TOC entry 5014 (class 2606 OID 48609)
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);


--
-- TOC entry 5028 (class 2606 OID 48694)
-- Name: service_catalogs service_catalogs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.service_catalogs
    ADD CONSTRAINT service_catalogs_pkey PRIMARY KEY (id);


--
-- TOC entry 5033 (class 2606 OID 48716)
-- Name: services services_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.services
    ADD CONSTRAINT services_pkey PRIMARY KEY (id);


--
-- TOC entry 5046 (class 2606 OID 48797)
-- Name: technician_profiles technician_profiles_employee_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_employee_code_key UNIQUE (employee_code);


--
-- TOC entry 5048 (class 2606 OID 48793)
-- Name: technician_profiles technician_profiles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_pkey PRIMARY KEY (id);


--
-- TOC entry 5050 (class 2606 OID 48795)
-- Name: technician_profiles technician_profiles_user_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_user_id_key UNIQUE (user_id);


--
-- TOC entry 5098 (class 2606 OID 50630)
-- Name: workshop_jobs uka446ggkxc735swvcdhhogoprs; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_jobs
    ADD CONSTRAINT uka446ggkxc735swvcdhhogoprs UNIQUE (booking_id);


--
-- TOC entry 5100 (class 2606 OID 50628)
-- Name: workshop_jobs ukftpfi0uvoey4pcygpbp8cd4ww; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_jobs
    ADD CONSTRAINT ukftpfi0uvoey4pcygpbp8cd4ww UNIQUE (reference);


--
-- TOC entry 5018 (class 2606 OID 48631)
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- TOC entry 5023 (class 2606 OID 48663)
-- Name: vehicles vehicles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.vehicles
    ADD CONSTRAINT vehicles_pkey PRIMARY KEY (id);


--
-- TOC entry 5096 (class 2606 OID 50610)
-- Name: workshop_job_events workshop_job_events_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_job_events
    ADD CONSTRAINT workshop_job_events_pkey PRIMARY KEY (id);


--
-- TOC entry 5102 (class 2606 OID 50626)
-- Name: workshop_jobs workshop_jobs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_jobs
    ADD CONSTRAINT workshop_jobs_pkey PRIMARY KEY (id);


--
-- TOC entry 5057 (class 1259 OID 48866)
-- Name: booking_assignments_booking_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_assignments_booking_id_index ON public.booking_assignments USING btree (booking_id);


--
-- TOC entry 5060 (class 1259 OID 48868)
-- Name: booking_assignments_manager_profile_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_assignments_manager_profile_id_index ON public.booking_assignments USING btree (assigned_by_manager_id);


--
-- TOC entry 5063 (class 1259 OID 48869)
-- Name: booking_assignments_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_assignments_status_index ON public.booking_assignments USING btree (status);


--
-- TOC entry 5064 (class 1259 OID 48867)
-- Name: booking_assignments_technician_profile_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_assignments_technician_profile_id_index ON public.booking_assignments USING btree (technician_profile_id);


--
-- TOC entry 5080 (class 1259 OID 49013)
-- Name: booking_inspection_results_attention_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspection_results_attention_index ON public.booking_inspection_results USING btree (booking_inspection_id, result) WHERE ((result)::text = ANY ((ARRAY['attention_required'::character varying, 'critical'::character varying])::text[]));


--
-- TOC entry 5081 (class 1259 OID 49011)
-- Name: booking_inspection_results_checklist_item_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspection_results_checklist_item_id_index ON public.booking_inspection_results USING btree (checklist_item_id);


--
-- TOC entry 5082 (class 1259 OID 49010)
-- Name: booking_inspection_results_inspection_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspection_results_inspection_id_index ON public.booking_inspection_results USING btree (booking_inspection_id);


--
-- TOC entry 5089 (class 1259 OID 49012)
-- Name: booking_inspection_results_result_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspection_results_result_index ON public.booking_inspection_results USING btree (result);


--
-- TOC entry 5073 (class 1259 OID 48973)
-- Name: booking_inspections_booking_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_booking_id_index ON public.booking_inspections USING btree (booking_id);


--
-- TOC entry 5074 (class 1259 OID 48977)
-- Name: booking_inspections_booking_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_booking_status_index ON public.booking_inspections USING btree (booking_id, status);


--
-- TOC entry 5075 (class 1259 OID 48974)
-- Name: booking_inspections_checklist_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_checklist_id_index ON public.booking_inspections USING btree (checklist_id);


--
-- TOC entry 5078 (class 1259 OID 48976)
-- Name: booking_inspections_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_status_index ON public.booking_inspections USING btree (status);


--
-- TOC entry 5079 (class 1259 OID 48975)
-- Name: booking_inspections_technician_profile_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_technician_profile_id_index ON public.booking_inspections USING btree (technician_profile_id);


--
-- TOC entry 5037 (class 1259 OID 48772)
-- Name: bookings_customer_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_customer_id_index ON public.bookings USING btree (customer_id);


--
-- TOC entry 5040 (class 1259 OID 48774)
-- Name: bookings_service_catalog_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_service_catalog_id_index ON public.bookings USING btree (service_catalog_id);


--
-- TOC entry 5041 (class 1259 OID 48883)
-- Name: bookings_service_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_service_id_index ON public.bookings USING btree (service_id) WHERE (service_id IS NOT NULL);


--
-- TOC entry 5042 (class 1259 OID 48775)
-- Name: bookings_status_date_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_status_date_index ON public.bookings USING btree (status, preferred_date);


--
-- TOC entry 5043 (class 1259 OID 48773)
-- Name: bookings_vehicle_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_vehicle_id_index ON public.bookings USING btree (vehicle_id);


--
-- TOC entry 5068 (class 1259 OID 48935)
-- Name: inspection_checklist_items_checklist_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX inspection_checklist_items_checklist_id_index ON public.inspection_checklist_items USING btree (checklist_id);


--
-- TOC entry 5071 (class 1259 OID 48936)
-- Name: inspection_checklist_items_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX inspection_checklist_items_status_index ON public.inspection_checklist_items USING btree (status);


--
-- TOC entry 5072 (class 1259 OID 48934)
-- Name: inspection_checklist_items_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX inspection_checklist_items_unique ON public.inspection_checklist_items USING btree (checklist_id, lower((area)::text), lower((check_name)::text));


--
-- TOC entry 5065 (class 1259 OID 48902)
-- Name: inspection_checklists_name_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX inspection_checklists_name_unique ON public.inspection_checklists USING btree (lower((name)::text));


--
-- TOC entry 5090 (class 1259 OID 49043)
-- Name: inspection_evidence_file_type_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX inspection_evidence_file_type_index ON public.inspection_evidence USING btree (file_type);


--
-- TOC entry 5093 (class 1259 OID 49041)
-- Name: inspection_evidence_result_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX inspection_evidence_result_id_index ON public.inspection_evidence USING btree (inspection_result_id);


--
-- TOC entry 5094 (class 1259 OID 49042)
-- Name: inspection_evidence_uploaded_by_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX inspection_evidence_uploaded_by_index ON public.inspection_evidence USING btree (uploaded_by);


--
-- TOC entry 5026 (class 1259 OID 48695)
-- Name: service_catalogs_name_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX service_catalogs_name_unique ON public.service_catalogs USING btree (lower((name)::text)) WHERE (deleted_at IS NULL);


--
-- TOC entry 5029 (class 1259 OID 48696)
-- Name: service_catalogs_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX service_catalogs_status_index ON public.service_catalogs USING btree (status) WHERE (deleted_at IS NULL);


--
-- TOC entry 5030 (class 1259 OID 48723)
-- Name: services_catalog_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX services_catalog_id_index ON public.services USING btree (service_catalog_id);


--
-- TOC entry 5031 (class 1259 OID 48722)
-- Name: services_catalog_name_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX services_catalog_name_unique ON public.services USING btree (service_catalog_id, lower((name)::text)) WHERE (deleted_at IS NULL);


--
-- TOC entry 5034 (class 1259 OID 48724)
-- Name: services_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX services_status_index ON public.services USING btree (status) WHERE (deleted_at IS NULL);


--
-- TOC entry 5044 (class 1259 OID 48803)
-- Name: technician_profiles_availability_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX technician_profiles_availability_index ON public.technician_profiles USING btree (availability_status);


--
-- TOC entry 5015 (class 1259 OID 48637)
-- Name: users_email_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX users_email_unique ON public.users USING btree (lower((email)::text)) WHERE (deleted_at IS NULL);


--
-- TOC entry 5016 (class 1259 OID 48638)
-- Name: users_phone_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX users_phone_unique ON public.users USING btree (phone) WHERE ((phone IS NOT NULL) AND (deleted_at IS NULL));


--
-- TOC entry 5019 (class 1259 OID 48639)
-- Name: users_role_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX users_role_id_index ON public.users USING btree (role_id);


--
-- TOC entry 5020 (class 1259 OID 48640)
-- Name: users_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX users_status_index ON public.users USING btree (status) WHERE (deleted_at IS NULL);


--
-- TOC entry 5021 (class 1259 OID 48669)
-- Name: vehicles_customer_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX vehicles_customer_id_index ON public.vehicles USING btree (customer_id);


--
-- TOC entry 5024 (class 1259 OID 48671)
-- Name: vehicles_registration_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX vehicles_registration_index ON public.vehicles USING btree (lower((registration_number)::text), lower((registration_region)::text)) WHERE ((registration_number IS NOT NULL) AND (deleted_at IS NULL));


--
-- TOC entry 5025 (class 1259 OID 48670)
-- Name: vehicles_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX vehicles_status_index ON public.vehicles USING btree (status) WHERE (deleted_at IS NULL);


--
-- TOC entry 5112 (class 2606 OID 48851)
-- Name: booking_assignments booking_assignments_booking_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_booking_id_fk FOREIGN KEY (booking_id) REFERENCES public.bookings(id) ON DELETE CASCADE;


--
-- TOC entry 5113 (class 2606 OID 48861)
-- Name: booking_assignments booking_assignments_manager_profile_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_manager_profile_id_fk FOREIGN KEY (assigned_by_manager_id) REFERENCES public.manager_profiles(id) ON DELETE RESTRICT;


--
-- TOC entry 5114 (class 2606 OID 48856)
-- Name: booking_assignments booking_assignments_technician_profile_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_technician_profile_id_fk FOREIGN KEY (technician_profile_id) REFERENCES public.technician_profiles(id) ON DELETE RESTRICT;


--
-- TOC entry 5120 (class 2606 OID 49005)
-- Name: booking_inspection_results booking_inspection_results_checklist_item_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspection_results
    ADD CONSTRAINT booking_inspection_results_checklist_item_id_fk FOREIGN KEY (checklist_item_id) REFERENCES public.inspection_checklist_items(id) ON DELETE RESTRICT;


--
-- TOC entry 5121 (class 2606 OID 49000)
-- Name: booking_inspection_results booking_inspection_results_inspection_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspection_results
    ADD CONSTRAINT booking_inspection_results_inspection_id_fk FOREIGN KEY (booking_inspection_id) REFERENCES public.booking_inspections(id) ON DELETE CASCADE;


--
-- TOC entry 5117 (class 2606 OID 48958)
-- Name: booking_inspections booking_inspections_booking_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_booking_id_fk FOREIGN KEY (booking_id) REFERENCES public.bookings(id) ON DELETE CASCADE;


--
-- TOC entry 5118 (class 2606 OID 48963)
-- Name: booking_inspections booking_inspections_checklist_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_checklist_id_fk FOREIGN KEY (checklist_id) REFERENCES public.inspection_checklists(id) ON DELETE RESTRICT;


--
-- TOC entry 5119 (class 2606 OID 48968)
-- Name: booking_inspections booking_inspections_technician_profile_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_technician_profile_id_fk FOREIGN KEY (technician_profile_id) REFERENCES public.technician_profiles(id) ON DELETE RESTRICT;


--
-- TOC entry 5106 (class 2606 OID 48757)
-- Name: bookings bookings_customer_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_customer_id_fk FOREIGN KEY (customer_id) REFERENCES public.users(id) ON DELETE RESTRICT;


--
-- TOC entry 5107 (class 2606 OID 48767)
-- Name: bookings bookings_service_catalog_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_service_catalog_id_fk FOREIGN KEY (service_catalog_id) REFERENCES public.service_catalogs(id) ON DELETE RESTRICT;


--
-- TOC entry 5108 (class 2606 OID 48876)
-- Name: bookings bookings_service_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_service_id_fk FOREIGN KEY (service_id) REFERENCES public.services(id) ON DELETE RESTRICT;


--
-- TOC entry 5109 (class 2606 OID 48762)
-- Name: bookings bookings_vehicle_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_vehicle_id_fk FOREIGN KEY (vehicle_id) REFERENCES public.vehicles(id) ON DELETE RESTRICT;


--
-- TOC entry 5125 (class 2606 OID 50636)
-- Name: workshop_jobs fk4aytnkg6ri13x9u5w67s57uvk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_jobs
    ADD CONSTRAINT fk4aytnkg6ri13x9u5w67s57uvk FOREIGN KEY (booking_id) REFERENCES public.bookings(id);


--
-- TOC entry 5124 (class 2606 OID 50631)
-- Name: workshop_job_events fkb1hg6ybmyrt46ob7bdflfvkt1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_job_events
    ADD CONSTRAINT fkb1hg6ybmyrt46ob7bdflfvkt1 FOREIGN KEY (job_id) REFERENCES public.workshop_jobs(id);


--
-- TOC entry 5126 (class 2606 OID 50641)
-- Name: workshop_jobs fkkufnaurxrgjclta0x3bnvjiu7; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_jobs
    ADD CONSTRAINT fkkufnaurxrgjclta0x3bnvjiu7 FOREIGN KEY (technician_profile_id) REFERENCES public.technician_profiles(id);


--
-- TOC entry 5115 (class 2606 OID 50530)
-- Name: inspection_checklists fkqav3co63wg3lhh6xd8obmee3n; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklists
    ADD CONSTRAINT fkqav3co63wg3lhh6xd8obmee3n FOREIGN KEY (service_catalog_id) REFERENCES public.service_catalogs(id);


--
-- TOC entry 5116 (class 2606 OID 48929)
-- Name: inspection_checklist_items inspection_checklist_items_checklist_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklist_items
    ADD CONSTRAINT inspection_checklist_items_checklist_id_fk FOREIGN KEY (checklist_id) REFERENCES public.inspection_checklists(id) ON DELETE RESTRICT;


--
-- TOC entry 5122 (class 2606 OID 49031)
-- Name: inspection_evidence inspection_evidence_result_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_evidence
    ADD CONSTRAINT inspection_evidence_result_id_fk FOREIGN KEY (inspection_result_id) REFERENCES public.booking_inspection_results(id) ON DELETE CASCADE;


--
-- TOC entry 5123 (class 2606 OID 49036)
-- Name: inspection_evidence inspection_evidence_uploaded_by_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_evidence
    ADD CONSTRAINT inspection_evidence_uploaded_by_fk FOREIGN KEY (uploaded_by) REFERENCES public.users(id) ON DELETE RESTRICT;


--
-- TOC entry 5111 (class 2606 OID 48822)
-- Name: manager_profiles manager_profiles_user_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_user_id_fk FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE RESTRICT;


--
-- TOC entry 5105 (class 2606 OID 48717)
-- Name: services services_catalog_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.services
    ADD CONSTRAINT services_catalog_id_fk FOREIGN KEY (service_catalog_id) REFERENCES public.service_catalogs(id) ON DELETE RESTRICT;


--
-- TOC entry 5110 (class 2606 OID 48798)
-- Name: technician_profiles technician_profiles_user_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_user_id_fk FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE RESTRICT;


--
-- TOC entry 5103 (class 2606 OID 48632)
-- Name: users users_role_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_role_id_fk FOREIGN KEY (role_id) REFERENCES public.roles(id) ON DELETE RESTRICT;


--
-- TOC entry 5104 (class 2606 OID 48664)
-- Name: vehicles vehicles_customer_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.vehicles
    ADD CONSTRAINT vehicles_customer_id_fk FOREIGN KEY (customer_id) REFERENCES public.users(id) ON DELETE RESTRICT;


-- Completed on 2026-11-05 11:57:59

--
-- PostgreSQL database dump complete
--

\unrestrict fd5WVz3X5wfiNK1VHyhZAxzRoxrnUadu7uk70Lrp52aKUD9naO8Fyh89xSW2lZW

