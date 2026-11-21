--
-- PostgreSQL database dump
--

\restrict Uba3H4TT3Fpdc6KokitbiUlYgCzvKkRg2Wq0B9pShe6bL6glhvTaxnJiiRdKWhM

-- Dumped from database version 18.3
-- Dumped by pg_dump version 18.3

-- Started on 2026-11-03 11:51:18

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
-- TOC entry 219 (class 1259 OID 49757)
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
    CONSTRAINT booking_assignments_status_check CHECK (((status)::text = ANY (ARRAY[('assigned'::character varying)::text, ('accepted'::character varying)::text, ('rejected'::character varying)::text, ('in_progress'::character varying)::text, ('completed'::character varying)::text, ('cancelled'::character varying)::text])))
);


ALTER TABLE public.booking_assignments OWNER TO postgres;

--
-- TOC entry 220 (class 1259 OID 49776)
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
-- TOC entry 221 (class 1259 OID 49777)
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
    CONSTRAINT booking_inspection_results_result_check CHECK (((result)::text = ANY (ARRAY[('not_checked'::character varying)::text, ('good'::character varying)::text, ('attention_required'::character varying)::text, ('critical'::character varying)::text, ('not_applicable'::character varying)::text])))
);


ALTER TABLE public.booking_inspection_results OWNER TO postgres;

--
-- TOC entry 222 (class 1259 OID 49794)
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
-- TOC entry 223 (class 1259 OID 49795)
-- Name: booking_inspections; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.booking_inspections (
    id bigint NOT NULL,
    booking_id bigint NOT NULL,
    checklist_id bigint NOT NULL,
    checklist_item_id bigint,
    technician_profile_id bigint NOT NULL,
    status character varying(20) DEFAULT 'pending'::character varying NOT NULL,
    overall_notes text,
    image_base64 text,
    result character varying(30) DEFAULT 'not_checked'::character varying NOT NULL,
    technician_notes text,
    started_at timestamp with time zone,
    completed_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT booking_inspections_dates_valid CHECK (((completed_at IS NULL) OR (started_at IS NULL) OR (completed_at >= started_at))),
    CONSTRAINT booking_inspections_status_check CHECK (((status)::text = ANY (ARRAY[('pending'::character varying)::text, ('in_progress'::character varying)::text, ('completed'::character varying)::text]))),
    CONSTRAINT booking_inspections_status_dates_valid CHECK ((((status)::text <> 'completed'::text) OR (completed_at IS NOT NULL))),
    CONSTRAINT booking_inspections_booking_item_technician_unique UNIQUE (booking_id, checklist_item_id, technician_profile_id)
);


ALTER TABLE public.booking_inspections OWNER TO postgres;

--
-- TOC entry 224 (class 1259 OID 49813)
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
-- TOC entry 225 (class 1259 OID 49814)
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
    CONSTRAINT bookings_preferred_contact_method_check CHECK (((preferred_contact_method)::text = ANY (ARRAY[('phone'::character varying)::text, ('sms'::character varying)::text, ('email'::character varying)::text]))),
    CONSTRAINT bookings_preferred_time_check CHECK (((preferred_time)::text = ANY (ARRAY[('morning'::character varying)::text, ('afternoon'::character varying)::text, ('no_preference'::character varying)::text]))),
    CONSTRAINT bookings_price_valid CHECK (((booking_price IS NULL) OR (booking_price >= (0)::numeric))),
    CONSTRAINT bookings_status_check CHECK (((status)::text = ANY (ARRAY[('requested'::character varying)::text, ('confirmed'::character varying)::text, ('assigned'::character varying)::text, ('in_progress'::character varying)::text, ('completed'::character varying)::text, ('cancelled'::character varying)::text, ('rejected'::character varying)::text])))
);


ALTER TABLE public.bookings OWNER TO postgres;

--
-- TOC entry 226 (class 1259 OID 49840)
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
-- TOC entry 227 (class 1259 OID 49841)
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
    CONSTRAINT inspection_checklist_items_status_check CHECK (((status)::text = ANY (ARRAY[('active'::character varying)::text, ('inactive'::character varying)::text])))
);


ALTER TABLE public.inspection_checklist_items OWNER TO postgres;

--
-- TOC entry 228 (class 1259 OID 49864)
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
-- TOC entry 229 (class 1259 OID 49865)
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
    CONSTRAINT inspection_checklists_status_check CHECK (((status)::text = ANY (ARRAY[('active'::character varying)::text, ('inactive'::character varying)::text])))
);


ALTER TABLE public.inspection_checklists OWNER TO postgres;

--
-- TOC entry 230 (class 1259 OID 49880)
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
-- TOC entry 231 (class 1259 OID 49881)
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
    CONSTRAINT inspection_evidence_file_type_check CHECK (((file_type)::text = ANY (ARRAY[('image'::character varying)::text, ('video'::character varying)::text]))),
    CONSTRAINT inspection_evidence_file_url_not_empty CHECK ((btrim(file_url) <> ''::text))
);


ALTER TABLE public.inspection_evidence OWNER TO postgres;

--
-- TOC entry 232 (class 1259 OID 49895)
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
-- TOC entry 233 (class 1259 OID 49896)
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
-- TOC entry 234 (class 1259 OID 49903)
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
-- TOC entry 235 (class 1259 OID 49904)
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
-- TOC entry 236 (class 1259 OID 49915)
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
-- TOC entry 237 (class 1259 OID 49916)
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
    CONSTRAINT service_catalogs_status_check CHECK (((status)::text = ANY (ARRAY[('active'::character varying)::text, ('inactive'::character varying)::text])))
);


ALTER TABLE public.service_catalogs OWNER TO postgres;

--
-- TOC entry 238 (class 1259 OID 49936)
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
-- TOC entry 239 (class 1259 OID 49937)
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
    CONSTRAINT services_status_check CHECK (((status)::text = ANY (ARRAY[('active'::character varying)::text, ('inactive'::character varying)::text])))
);


ALTER TABLE public.services OWNER TO postgres;

--
-- TOC entry 240 (class 1259 OID 49957)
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
-- TOC entry 241 (class 1259 OID 49958)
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
    CONSTRAINT technician_profiles_availability_status_check CHECK (((availability_status)::text = ANY (ARRAY[('available'::character varying)::text, ('unavailable'::character varying)::text, ('on_leave'::character varying)::text]))),
    CONSTRAINT technician_profiles_employee_code_not_empty CHECK ((btrim((employee_code)::text) <> ''::text)),
    CONSTRAINT technician_profiles_experience_valid CHECK (((experience_years IS NULL) OR (experience_years >= 0)))
);


ALTER TABLE public.technician_profiles OWNER TO postgres;

--
-- TOC entry 242 (class 1259 OID 49969)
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
-- TOC entry 243 (class 1259 OID 49970)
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
    CONSTRAINT users_status_check CHECK (((status)::text = ANY (ARRAY[('active'::character varying)::text, ('inactive'::character varying)::text, ('suspended'::character varying)::text])))
);


ALTER TABLE public.users OWNER TO postgres;

--
-- TOC entry 244 (class 1259 OID 49987)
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
-- TOC entry 245 (class 1259 OID 49988)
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
    CONSTRAINT vehicles_status_check CHECK (((status)::text = ANY (ARRAY[('active'::character varying)::text, ('inactive'::character varying)::text]))),
    CONSTRAINT vehicles_year_valid CHECK (((manufacturing_year >= 1900) AND (manufacturing_year <= 2200)))
);


ALTER TABLE public.vehicles OWNER TO postgres;

--
-- TOC entry 246 (class 1259 OID 50008)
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
-- TOC entry 5253 (class 0 OID 49757)
-- Dependencies: 219
-- Data for Name: booking_assignments; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.booking_assignments (id, booking_id, technician_profile_id, assigned_by_manager_id, assigned_at, status, notes, started_at, completed_at, created_at, updated_at) FROM stdin;
1	1	1	1	2026-10-31 23:16:24.234678+05:30	assigned	Assigned Ajay Sharma for this service.	\N	\N	2026-10-31 23:16:24.234678+05:30	2026-10-31 23:16:24.234678+05:30
2	3	1	1	2026-11-03 10:54:55.45896+05:30	assigned	\N	\N	\N	2026-11-03 10:54:55.45896+05:30	2026-11-03 10:54:55.45896+05:30
3	4	1	1	2026-11-03 11:00:24.810163+05:30	assigned	\N	\N	\N	2026-11-03 11:00:24.810163+05:30	2026-11-03 11:00:24.810163+05:30
\.


--
-- TOC entry 5255 (class 0 OID 49777)
-- Dependencies: 221
-- Data for Name: booking_inspection_results; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.booking_inspection_results (id, booking_inspection_id, checklist_item_id, result, technician_notes, measurement_value, measurement_unit, checked_at, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5257 (class 0 OID 49795)
-- Dependencies: 223
-- Data for Name: booking_inspections; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.booking_inspections (id, booking_id, checklist_id, technician_profile_id, status, overall_notes, started_at, completed_at, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5259 (class 0 OID 49814)
-- Dependencies: 225
-- Data for Name: bookings; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.bookings (id, booking_reference, customer_id, vehicle_id, service_catalog_id, preferred_date, preferred_time, scheduled_at, preferred_contact_method, customer_notes, manager_notes, booking_price, currency, status, created_at, updated_at, cancelled_at, completed_at, service_id, previous_scheduled_at, reschedule_reason, rescheduled_at) FROM stdin;
2	BK-20261031232052-766357	2	1	\N	2026-11-01	morning	\N	phone	Please change the oil	check and change	599.00	INR	cancelled	2026-10-31 23:20:52.628996+05:30	2026-10-31 23:30:00.174024+05:30	2026-10-31 23:30:00.171506+05:30	\N	1	\N	\N	\N
1	BK-20261031230037-242651	2	1	1	2026-11-02	morning	2026-11-01 08:30:00+05:30	phone	Please check the brakes during servicing.	\N	2499.00	INR	assigned	2026-10-31 23:00:37.139125+05:30	2026-10-31 23:37:04.009172+05:30	\N	\N	\N	\N	No available technician	2026-10-31 23:37:03.986877+05:30
3	BK-20261103101104-772204	2	1	1	2026-11-04	morning	\N	phone	Basic service	\N	2499.00	INR	assigned	2026-11-03 10:11:04.904452+05:30	2026-11-03 10:54:55.489204+05:30	\N	\N	\N	\N	\N	\N
4	BK-20261103105934-485544	2	1	1	2026-11-04	morning	\N	phone	\N	\N	2499.00	INR	assigned	2026-11-03 10:59:34.958786+05:30	2026-11-03 11:00:24.813164+05:30	\N	\N	\N	\N	\N	\N
\.


--
-- TOC entry 5261 (class 0 OID 49841)
-- Dependencies: 227
-- Data for Name: inspection_checklist_items; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.inspection_checklist_items (id, checklist_id, area, check_name, description, display_order, is_required, status, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5263 (class 0 OID 49865)
-- Dependencies: 229
-- Data for Name: inspection_checklists; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.inspection_checklists (id, name, description, status, created_at, updated_at, service_catalog_id) FROM stdin;
\.


--
-- TOC entry 5265 (class 0 OID 49881)
-- Dependencies: 231
-- Data for Name: inspection_evidence; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.inspection_evidence (id, inspection_result_id, file_url, file_type, caption, uploaded_by, created_at) FROM stdin;
\.


--
-- TOC entry 5267 (class 0 OID 49896)
-- Dependencies: 233
-- Data for Name: manager_profiles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.manager_profiles (id, user_id, employee_code, designation, department, joining_date) FROM stdin;
1	1	MGR001	Service Manager	Operations	2026-10-28
\.


--
-- TOC entry 5269 (class 0 OID 49904)
-- Dependencies: 235
-- Data for Name: roles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.roles (id, name, description, created_at, updated_at) FROM stdin;
1	customer	Customer using the services	2026-10-27 10:33:23.857698+05:30	2026-10-27 10:33:23.857698+05:30
2	technician	Technician responsible for service work	2026-10-27 10:33:23.857698+05:30	2026-10-27 10:33:23.857698+05:30
3	manager	Manager responsible for managing operations	2026-10-27 10:33:23.857698+05:30	2026-10-27 10:33:23.857698+05:30
\.


--
-- TOC entry 5271 (class 0 OID 49916)
-- Dependencies: 237
-- Data for Name: service_catalogs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.service_catalogs (id, name, description, package_price, currency, estimated_duration_minutes, status, created_at, updated_at, deleted_at) FROM stdin;
1	Basic Service	Routine vehicle maintenance package	2499.00	INR	120	active	2026-10-28 22:38:45.533464+05:30	2026-10-28 22:38:45.533464+05:30	\N
\.


--
-- TOC entry 5273 (class 0 OID 49937)
-- Dependencies: 239
-- Data for Name: services; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.services (id, service_catalog_id, name, description, estimated_duration_minutes, status, created_at, updated_at, deleted_at, is_individually_bookable, individual_price) FROM stdin;
1	1	Oil Change	Replace engine oil	30	active	2026-10-28 22:39:20.661107+05:30	2026-10-28 22:39:20.661107+05:30	\N	t	599.00
2	1	General Inspection	Inspect essential vehicle components	20	active	2026-10-28 22:40:17.097329+05:30	2026-10-28 22:40:17.097329+05:30	\N	f	\N
\.


--
-- TOC entry 5275 (class 0 OID 49958)
-- Dependencies: 241
-- Data for Name: technician_profiles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.technician_profiles (id, user_id, employee_code, specialization, experience_years, joining_date, availability_status) FROM stdin;
1	3	TECH001	Engine diagnostics	5	2026-10-28	available
\.


--
-- TOC entry 5277 (class 0 OID 49970)
-- Dependencies: 243
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (id, role_id, first_name, last_name, email, phone, password, status, created_at, updated_at, deleted_at) FROM stdin;
1	3	Arun	Kumar	arun@example.com	9876543212	$2a$12$N2HeHBK1t8U4V.moG4ZKre90Z8L7Tk8J5vWHNJYjg5qJ4eo.6IU7m	active	2026-10-28 20:45:27.252066+05:30	2026-10-28 20:45:27.252066+05:30	\N
2	1	Raghav	Kumar	raghav@example.com	9876543210	$2a$12$cC1mKPVLhgEKN4ldDtUPzeYrgz1XQhKNTg3A27/sK3NlbAD/J2IeW	active	2026-10-28 20:46:23.701196+05:30	2026-10-28 20:46:23.701196+05:30	\N
3	2	Ajay	Sharma	ajay@example.com	9876543211	$2a$12$MVKdF0V9C5Eu2u4PUAPMyO.zilIl09fBCpreC0649ZNoAg3zTPlAu	active	2026-10-28 20:47:33.92942+05:30	2026-10-28 20:47:33.92942+05:30	\N
4	1	Charan	Vamshi	charan@gmail.com	7894562586	$2a$12$C4quOAm3XXVIxLS.hpxp7OfqPupoo8BN2AXBWCtUEbioAbBEuxW1m	active	2026-11-01 00:36:12.244655+05:30	2026-11-01 00:36:12.244655+05:30	\N
\.


--
-- TOC entry 5279 (class 0 OID 49988)
-- Dependencies: 245
-- Data for Name: vehicles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.vehicles (id, customer_id, registration_number, registration_region, make, model, manufacturing_year, series, variant, colour, status, created_at, updated_at, deleted_at) FROM stdin;
1	2	KA01AB1234	Karnataka	BMW	320d	2021	3 Series	Luxury Line	Black	active	2026-10-28 22:16:08.99178+05:30	2026-10-28 22:17:54.556956+05:30	\N
\.


--
-- TOC entry 5286 (class 0 OID 0)
-- Dependencies: 220
-- Name: booking_assignments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.booking_assignments_id_seq', 3, true);


--
-- TOC entry 5287 (class 0 OID 0)
-- Dependencies: 222
-- Name: booking_inspection_results_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.booking_inspection_results_id_seq', 1, false);


--
-- TOC entry 5288 (class 0 OID 0)
-- Dependencies: 224
-- Name: booking_inspections_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.booking_inspections_id_seq', 1, false);


--
-- TOC entry 5289 (class 0 OID 0)
-- Dependencies: 226
-- Name: bookings_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.bookings_id_seq', 4, true);


--
-- TOC entry 5290 (class 0 OID 0)
-- Dependencies: 228
-- Name: inspection_checklist_items_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.inspection_checklist_items_id_seq', 1, false);


--
-- TOC entry 5291 (class 0 OID 0)
-- Dependencies: 230
-- Name: inspection_checklists_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.inspection_checklists_id_seq', 1, false);


--
-- TOC entry 5292 (class 0 OID 0)
-- Dependencies: 232
-- Name: inspection_evidence_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.inspection_evidence_id_seq', 1, false);


--
-- TOC entry 5293 (class 0 OID 0)
-- Dependencies: 234
-- Name: manager_profiles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.manager_profiles_id_seq', 1, true);


--
-- TOC entry 5294 (class 0 OID 0)
-- Dependencies: 236
-- Name: roles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.roles_id_seq', 3, true);


--
-- TOC entry 5295 (class 0 OID 0)
-- Dependencies: 238
-- Name: service_catalogs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.service_catalogs_id_seq', 1, true);


--
-- TOC entry 5296 (class 0 OID 0)
-- Dependencies: 240
-- Name: services_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.services_id_seq', 2, true);


--
-- TOC entry 5297 (class 0 OID 0)
-- Dependencies: 242
-- Name: technician_profiles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.technician_profiles_id_seq', 1, true);


--
-- TOC entry 5298 (class 0 OID 0)
-- Dependencies: 244
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.users_id_seq', 4, true);


--
-- TOC entry 5299 (class 0 OID 0)
-- Dependencies: 246
-- Name: vehicles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.vehicles_id_seq', 1, true);


--
-- TOC entry 5003 (class 2606 OID 50010)
-- Name: booking_assignments booking_assignments_booking_technician_unique; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_booking_technician_unique UNIQUE (booking_id, technician_profile_id);


--
-- TOC entry 5006 (class 2606 OID 50012)
-- Name: booking_assignments booking_assignments_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_pkey PRIMARY KEY (id);


--
-- TOC entry 5013 (class 2606 OID 50250)
-- Name: booking_inspection_results booking_inspection_results_inspection_item_unique; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspection_results
    ADD CONSTRAINT booking_inspection_results_inspection_item_unique UNIQUE (booking_inspection_id, checklist_item_id);


--
-- TOC entry 5015 (class 2606 OID 50014)
-- Name: booking_inspection_results booking_inspection_results_item_unique; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspection_results
    ADD CONSTRAINT booking_inspection_results_item_unique UNIQUE (booking_inspection_id, checklist_item_id);


--
-- TOC entry 5017 (class 2606 OID 50016)
-- Name: booking_inspection_results booking_inspection_results_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspection_results
    ADD CONSTRAINT booking_inspection_results_pkey PRIMARY KEY (id);


--
-- TOC entry 5023 (class 2606 OID 50018)
-- Name: booking_inspections booking_inspections_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_pkey PRIMARY KEY (id);


--
-- TOC entry 5027 (class 2606 OID 50020)
-- Name: bookings bookings_booking_reference_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_booking_reference_key UNIQUE (booking_reference);


--
-- TOC entry 5030 (class 2606 OID 50022)
-- Name: bookings bookings_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_pkey PRIMARY KEY (id);


--
-- TOC entry 5037 (class 2606 OID 50024)
-- Name: inspection_checklist_items inspection_checklist_items_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklist_items
    ADD CONSTRAINT inspection_checklist_items_pkey PRIMARY KEY (id);


--
-- TOC entry 5042 (class 2606 OID 50026)
-- Name: inspection_checklists inspection_checklists_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklists
    ADD CONSTRAINT inspection_checklists_pkey PRIMARY KEY (id);


--
-- TOC entry 5045 (class 2606 OID 50028)
-- Name: inspection_evidence inspection_evidence_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_evidence
    ADD CONSTRAINT inspection_evidence_pkey PRIMARY KEY (id);


--
-- TOC entry 5049 (class 2606 OID 50030)
-- Name: manager_profiles manager_profiles_employee_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_employee_code_key UNIQUE (employee_code);


--
-- TOC entry 5051 (class 2606 OID 50032)
-- Name: manager_profiles manager_profiles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_pkey PRIMARY KEY (id);


--
-- TOC entry 5053 (class 2606 OID 50034)
-- Name: manager_profiles manager_profiles_user_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_user_id_key UNIQUE (user_id);


--
-- TOC entry 5055 (class 2606 OID 50036)
-- Name: roles roles_name_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_name_key UNIQUE (name);


--
-- TOC entry 5057 (class 2606 OID 50038)
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);


--
-- TOC entry 5060 (class 2606 OID 50040)
-- Name: service_catalogs service_catalogs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.service_catalogs
    ADD CONSTRAINT service_catalogs_pkey PRIMARY KEY (id);


--
-- TOC entry 5065 (class 2606 OID 50042)
-- Name: services services_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.services
    ADD CONSTRAINT services_pkey PRIMARY KEY (id);


--
-- TOC entry 5069 (class 2606 OID 50044)
-- Name: technician_profiles technician_profiles_employee_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_employee_code_key UNIQUE (employee_code);


--
-- TOC entry 5071 (class 2606 OID 50046)
-- Name: technician_profiles technician_profiles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_pkey PRIMARY KEY (id);


--
-- TOC entry 5073 (class 2606 OID 50048)
-- Name: technician_profiles technician_profiles_user_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_user_id_key UNIQUE (user_id);


--
-- TOC entry 5077 (class 2606 OID 50050)
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- TOC entry 5082 (class 2606 OID 50052)
-- Name: vehicles vehicles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.vehicles
    ADD CONSTRAINT vehicles_pkey PRIMARY KEY (id);


--
-- TOC entry 5001 (class 1259 OID 50053)
-- Name: booking_assignments_booking_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_assignments_booking_id_index ON public.booking_assignments USING btree (booking_id);


--
-- TOC entry 5004 (class 1259 OID 50054)
-- Name: booking_assignments_manager_profile_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_assignments_manager_profile_id_index ON public.booking_assignments USING btree (assigned_by_manager_id);


--
-- TOC entry 5007 (class 1259 OID 50055)
-- Name: booking_assignments_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_assignments_status_index ON public.booking_assignments USING btree (status);


--
-- TOC entry 5008 (class 1259 OID 50056)
-- Name: booking_assignments_technician_profile_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_assignments_technician_profile_id_index ON public.booking_assignments USING btree (technician_profile_id);


--
-- TOC entry 5009 (class 1259 OID 50057)
-- Name: booking_inspection_results_attention_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspection_results_attention_index ON public.booking_inspection_results USING btree (booking_inspection_id, result) WHERE ((result)::text = ANY (ARRAY[('attention_required'::character varying)::text, ('critical'::character varying)::text]));


--
-- TOC entry 5010 (class 1259 OID 50058)
-- Name: booking_inspection_results_checklist_item_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspection_results_checklist_item_id_index ON public.booking_inspection_results USING btree (checklist_item_id);


--
-- TOC entry 5011 (class 1259 OID 50059)
-- Name: booking_inspection_results_inspection_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspection_results_inspection_id_index ON public.booking_inspection_results USING btree (booking_inspection_id);


--
-- TOC entry 5018 (class 1259 OID 50060)
-- Name: booking_inspection_results_result_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspection_results_result_index ON public.booking_inspection_results USING btree (result);


--
-- TOC entry 5019 (class 1259 OID 50061)
-- Name: booking_inspections_booking_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_booking_id_index ON public.booking_inspections USING btree (booking_id);


--
-- TOC entry 5020 (class 1259 OID 50062)
-- Name: booking_inspections_booking_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_booking_status_index ON public.booking_inspections USING btree (booking_id, status);


--
-- TOC entry 5021 (class 1259 OID 50063)
-- Name: booking_inspections_checklist_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_checklist_id_index ON public.booking_inspections USING btree (checklist_id);


--
-- TOC entry 5190 (class 1259 OID 50067)
-- Name: booking_inspections_checklist_item_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_checklist_item_id_index ON public.booking_inspections USING btree (checklist_item_id);


--
-- TOC entry 5024 (class 1259 OID 50064)
-- Name: booking_inspections_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_status_index ON public.booking_inspections USING btree (status);


--
-- TOC entry 5025 (class 1259 OID 50065)
-- Name: booking_inspections_technician_profile_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_technician_profile_id_index ON public.booking_inspections USING btree (technician_profile_id);


--
-- TOC entry 5028 (class 1259 OID 50066)
-- Name: bookings_customer_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_customer_id_index ON public.bookings USING btree (customer_id);


--
-- TOC entry 5031 (class 1259 OID 50067)
-- Name: bookings_service_catalog_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_service_catalog_id_index ON public.bookings USING btree (service_catalog_id);


--
-- TOC entry 5032 (class 1259 OID 50068)
-- Name: bookings_service_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_service_id_index ON public.bookings USING btree (service_id) WHERE (service_id IS NOT NULL);


--
-- TOC entry 5033 (class 1259 OID 50069)
-- Name: bookings_status_date_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_status_date_index ON public.bookings USING btree (status, preferred_date);


--
-- TOC entry 5034 (class 1259 OID 50070)
-- Name: bookings_vehicle_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_vehicle_id_index ON public.bookings USING btree (vehicle_id);


--
-- TOC entry 5035 (class 1259 OID 50071)
-- Name: inspection_checklist_items_checklist_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX inspection_checklist_items_checklist_id_index ON public.inspection_checklist_items USING btree (checklist_id);


--
-- TOC entry 5038 (class 1259 OID 50072)
-- Name: inspection_checklist_items_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX inspection_checklist_items_status_index ON public.inspection_checklist_items USING btree (status);


--
-- TOC entry 5039 (class 1259 OID 50073)
-- Name: inspection_checklist_items_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX inspection_checklist_items_unique ON public.inspection_checklist_items USING btree (checklist_id, lower((area)::text), lower((check_name)::text));


--
-- TOC entry 5040 (class 1259 OID 50074)
-- Name: inspection_checklists_name_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX inspection_checklists_name_unique ON public.inspection_checklists USING btree (lower((name)::text));


--
-- TOC entry 5043 (class 1259 OID 50075)
-- Name: inspection_evidence_file_type_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX inspection_evidence_file_type_index ON public.inspection_evidence USING btree (file_type);


--
-- TOC entry 5046 (class 1259 OID 50076)
-- Name: inspection_evidence_result_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX inspection_evidence_result_id_index ON public.inspection_evidence USING btree (inspection_result_id);


--
-- TOC entry 5047 (class 1259 OID 50077)
-- Name: inspection_evidence_uploaded_by_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX inspection_evidence_uploaded_by_index ON public.inspection_evidence USING btree (uploaded_by);


--
-- TOC entry 5058 (class 1259 OID 50078)
-- Name: service_catalogs_name_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX service_catalogs_name_unique ON public.service_catalogs USING btree (lower((name)::text)) WHERE (deleted_at IS NULL);


--
-- TOC entry 5061 (class 1259 OID 50079)
-- Name: service_catalogs_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX service_catalogs_status_index ON public.service_catalogs USING btree (status) WHERE (deleted_at IS NULL);


--
-- TOC entry 5062 (class 1259 OID 50080)
-- Name: services_catalog_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX services_catalog_id_index ON public.services USING btree (service_catalog_id);


--
-- TOC entry 5063 (class 1259 OID 50081)
-- Name: services_catalog_name_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX services_catalog_name_unique ON public.services USING btree (service_catalog_id, lower((name)::text)) WHERE (deleted_at IS NULL);


--
-- TOC entry 5066 (class 1259 OID 50082)
-- Name: services_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX services_status_index ON public.services USING btree (status) WHERE (deleted_at IS NULL);


--
-- TOC entry 5067 (class 1259 OID 50083)
-- Name: technician_profiles_availability_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX technician_profiles_availability_index ON public.technician_profiles USING btree (availability_status);


--
-- TOC entry 5074 (class 1259 OID 50084)
-- Name: users_email_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX users_email_unique ON public.users USING btree (lower((email)::text)) WHERE (deleted_at IS NULL);


--
-- TOC entry 5075 (class 1259 OID 50085)
-- Name: users_phone_unique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX users_phone_unique ON public.users USING btree (phone) WHERE ((phone IS NOT NULL) AND (deleted_at IS NULL));


--
-- TOC entry 5078 (class 1259 OID 50086)
-- Name: users_role_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX users_role_id_index ON public.users USING btree (role_id);


--
-- TOC entry 5079 (class 1259 OID 50087)
-- Name: users_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX users_status_index ON public.users USING btree (status) WHERE (deleted_at IS NULL);


--
-- TOC entry 5080 (class 1259 OID 50088)
-- Name: vehicles_customer_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX vehicles_customer_id_index ON public.vehicles USING btree (customer_id);


--
-- TOC entry 5083 (class 1259 OID 50089)
-- Name: vehicles_registration_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX vehicles_registration_index ON public.vehicles USING btree (lower((registration_number)::text), lower((registration_region)::text)) WHERE ((registration_number IS NOT NULL) AND (deleted_at IS NULL));


--
-- TOC entry 5084 (class 1259 OID 50090)
-- Name: vehicles_status_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX vehicles_status_index ON public.vehicles USING btree (status) WHERE (deleted_at IS NULL);


--
-- TOC entry 5085 (class 2606 OID 50091)
-- Name: booking_assignments booking_assignments_booking_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_booking_id_fk FOREIGN KEY (booking_id) REFERENCES public.bookings(id) ON DELETE CASCADE;


--
-- TOC entry 5086 (class 2606 OID 50096)
-- Name: booking_assignments booking_assignments_manager_profile_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_manager_profile_id_fk FOREIGN KEY (assigned_by_manager_id) REFERENCES public.manager_profiles(id) ON DELETE RESTRICT;


--
-- TOC entry 5087 (class 2606 OID 50101)
-- Name: booking_assignments booking_assignments_technician_profile_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_technician_profile_id_fk FOREIGN KEY (technician_profile_id) REFERENCES public.technician_profiles(id) ON DELETE RESTRICT;


--
-- TOC entry 5088 (class 2606 OID 50106)
-- Name: booking_inspection_results booking_inspection_results_checklist_item_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspection_results
    ADD CONSTRAINT booking_inspection_results_checklist_item_id_fk FOREIGN KEY (checklist_item_id) REFERENCES public.inspection_checklist_items(id) ON DELETE RESTRICT;


--
-- TOC entry 5089 (class 2606 OID 50111)
-- Name: booking_inspection_results booking_inspection_results_inspection_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspection_results
    ADD CONSTRAINT booking_inspection_results_inspection_id_fk FOREIGN KEY (booking_inspection_id) REFERENCES public.booking_inspections(id) ON DELETE CASCADE;


--
-- TOC entry 5090 (class 2606 OID 50116)
-- Name: booking_inspections booking_inspections_booking_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_booking_id_fk FOREIGN KEY (booking_id) REFERENCES public.bookings(id) ON DELETE CASCADE;


--
-- TOC entry 5091 (class 2606 OID 50121)
-- Name: booking_inspections booking_inspections_checklist_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_checklist_id_fk FOREIGN KEY (checklist_id) REFERENCES public.inspection_checklists(id) ON DELETE RESTRICT;


--
-- TOC entry 5191 (class 2606 OID 50127)
-- Name: booking_inspections booking_inspections_checklist_item_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_checklist_item_id_fk FOREIGN KEY (checklist_item_id) REFERENCES public.inspection_checklist_items(id) ON DELETE RESTRICT;


--
-- TOC entry 5092 (class 2606 OID 50126)
-- Name: booking_inspections booking_inspections_technician_profile_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_technician_profile_id_fk FOREIGN KEY (technician_profile_id) REFERENCES public.technician_profiles(id) ON DELETE RESTRICT;


--
-- TOC entry 5093 (class 2606 OID 50131)
-- Name: bookings bookings_customer_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_customer_id_fk FOREIGN KEY (customer_id) REFERENCES public.users(id) ON DELETE RESTRICT;


--
-- TOC entry 5094 (class 2606 OID 50136)
-- Name: bookings bookings_service_catalog_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_service_catalog_id_fk FOREIGN KEY (service_catalog_id) REFERENCES public.service_catalogs(id) ON DELETE RESTRICT;


--
-- TOC entry 5095 (class 2606 OID 50141)
-- Name: bookings bookings_service_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_service_id_fk FOREIGN KEY (service_id) REFERENCES public.services(id) ON DELETE RESTRICT;


--
-- TOC entry 5096 (class 2606 OID 50146)
-- Name: bookings bookings_vehicle_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_vehicle_id_fk FOREIGN KEY (vehicle_id) REFERENCES public.vehicles(id) ON DELETE RESTRICT;


--
-- TOC entry 5098 (class 2606 OID 50251)
-- Name: inspection_checklists fkqav3co63wg3lhh6xd8obmee3n; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklists
    ADD CONSTRAINT fkqav3co63wg3lhh6xd8obmee3n FOREIGN KEY (service_catalog_id) REFERENCES public.service_catalogs(id);


--
-- TOC entry 5097 (class 2606 OID 50151)
-- Name: inspection_checklist_items inspection_checklist_items_checklist_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklist_items
    ADD CONSTRAINT inspection_checklist_items_checklist_id_fk FOREIGN KEY (checklist_id) REFERENCES public.inspection_checklists(id) ON DELETE RESTRICT;


--
-- TOC entry 5099 (class 2606 OID 50156)
-- Name: inspection_evidence inspection_evidence_result_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_evidence
    ADD CONSTRAINT inspection_evidence_result_id_fk FOREIGN KEY (inspection_result_id) REFERENCES public.booking_inspection_results(id) ON DELETE CASCADE;


--
-- TOC entry 5100 (class 2606 OID 50161)
-- Name: inspection_evidence inspection_evidence_uploaded_by_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_evidence
    ADD CONSTRAINT inspection_evidence_uploaded_by_fk FOREIGN KEY (uploaded_by) REFERENCES public.users(id) ON DELETE RESTRICT;


--
-- TOC entry 5101 (class 2606 OID 50166)
-- Name: manager_profiles manager_profiles_user_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_user_id_fk FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE RESTRICT;


--
-- TOC entry 5102 (class 2606 OID 50171)
-- Name: services services_catalog_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.services
    ADD CONSTRAINT services_catalog_id_fk FOREIGN KEY (service_catalog_id) REFERENCES public.service_catalogs(id) ON DELETE RESTRICT;


--
-- TOC entry 5103 (class 2606 OID 50176)
-- Name: technician_profiles technician_profiles_user_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_user_id_fk FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE RESTRICT;


--
-- TOC entry 5104 (class 2606 OID 50181)
-- Name: users users_role_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_role_id_fk FOREIGN KEY (role_id) REFERENCES public.roles(id) ON DELETE RESTRICT;


--
-- TOC entry 5105 (class 2606 OID 50186)
-- Name: vehicles vehicles_customer_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.vehicles
    ADD CONSTRAINT vehicles_customer_id_fk FOREIGN KEY (customer_id) REFERENCES public.users(id) ON DELETE RESTRICT;


-- Completed on 2026-11-03 11:51:19

--
-- PostgreSQL database dump complete
--

\unrestrict Uba3H4TT3Fpdc6KokitbiUlYgCzvKkRg2Wq0B9pShe6bL6glhvTaxnJiiRdKWhM

