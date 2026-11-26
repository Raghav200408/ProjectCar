--
-- PostgreSQL database dump
--

\restrict cP0sTRUQKIcFVkhC3vQXKCE1qo6kYhZAauJPKatrvNXSGdFrCLJXFTN9ukde4F2

-- Dumped from database version 16.15 (Ubuntu 16.15-0ubuntu0.24.04.1)
-- Dumped by pg_dump version 16.15 (Ubuntu 16.15-0ubuntu0.24.04.1)

-- Started on 2026-11-26 14:04:02 IST

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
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
-- TOC entry 215 (class 1259 OID 158445)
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
                                            updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


ALTER TABLE public.booking_assignments OWNER TO postgres;

--
-- TOC entry 216 (class 1259 OID 158454)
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
-- TOC entry 217 (class 1259 OID 158455)
-- Name: booking_inspections; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.booking_inspections (
                                            id bigint NOT NULL,
                                            booking_id bigint NOT NULL,
                                            checklist_id bigint NOT NULL,
                                            technician_profile_id bigint NOT NULL,
                                            status character varying(20) DEFAULT 'pending'::character varying NOT NULL,
                                            started_at timestamp with time zone,
                                            completed_at timestamp with time zone,
                                            created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                            updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                            image_base64 text,
                                            result character varying(30) DEFAULT 'not_checked'::character varying NOT NULL,
                                            technician_notes text,
                                            checklist_item_id bigint,
                                            booking_inspection_id bigint,
                                            measurement_value numeric(12,3),
                                            measurement_unit character varying(30),
                                            overall_notes text
);


ALTER TABLE public.booking_inspections OWNER TO postgres;

--
-- TOC entry 218 (class 1259 OID 158464)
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
-- TOC entry 219 (class 1259 OID 158465)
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
                                 rescheduled_at timestamp(6) with time zone
);


ALTER TABLE public.bookings OWNER TO postgres;

--
-- TOC entry 220 (class 1259 OID 158474)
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
-- TOC entry 221 (class 1259 OID 158475)
-- Name: inspection_checklist_item_reasons; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.inspection_checklist_item_reasons (
                                                          checklist_item_id bigint NOT NULL,
                                                          measurable boolean DEFAULT false NOT NULL,
                                                          reason text,
                                                          units text,
                                                          id bigint NOT NULL
);


ALTER TABLE public.inspection_checklist_item_reasons OWNER TO postgres;

--
-- TOC entry 248 (class 1259 OID 158797)
-- Name: inspection_checklist_item_reasons_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.inspection_checklist_item_reasons ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.inspection_checklist_item_reasons_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 222 (class 1259 OID 158479)
-- Name: inspection_checklist_items; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.inspection_checklist_items (
                                                   id bigint NOT NULL,
                                                   checklist_id bigint NOT NULL,
                                                   check_name character varying(200) NOT NULL,
                                                   description text,
                                                   display_order integer DEFAULT 1 NOT NULL,
                                                   is_required boolean DEFAULT true NOT NULL,
                                                   status character varying(20) DEFAULT 'active'::character varying NOT NULL,
                                                   created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                                   updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


ALTER TABLE public.inspection_checklist_items OWNER TO postgres;

--
-- TOC entry 223 (class 1259 OID 158489)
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
-- TOC entry 224 (class 1259 OID 158490)
-- Name: inspection_checklists; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.inspection_checklists (
                                              id bigint NOT NULL,
                                              name character varying(150) NOT NULL,
                                              status character varying(20) DEFAULT 'active'::character varying NOT NULL,
                                              created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                              updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                              inspection_id bigint
);


ALTER TABLE public.inspection_checklists OWNER TO postgres;

--
-- TOC entry 225 (class 1259 OID 158496)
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
-- TOC entry 247 (class 1259 OID 158769)
-- Name: inspections; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.inspections (
                                    id bigint NOT NULL,
                                    name character varying(255) NOT NULL
);


ALTER TABLE public.inspections OWNER TO postgres;

--
-- TOC entry 246 (class 1259 OID 158768)
-- Name: inspections_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.inspections ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.inspections_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 226 (class 1259 OID 158497)
-- Name: manager_profiles; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.manager_profiles (
                                         id bigint NOT NULL,
                                         user_id bigint NOT NULL,
                                         employee_code character varying(50) NOT NULL,
                                         designation character varying(100),
                                         department character varying(100),
                                         joining_date date
);


ALTER TABLE public.manager_profiles OWNER TO postgres;

--
-- TOC entry 227 (class 1259 OID 158500)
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
-- TOC entry 228 (class 1259 OID 158501)
-- Name: masterdata_reasons; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.masterdata_reasons (
                                           id bigint NOT NULL,
                                           reasons text NOT NULL
);


ALTER TABLE public.masterdata_reasons OWNER TO postgres;

--
-- TOC entry 229 (class 1259 OID 158506)
-- Name: masterdata_reasons_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.masterdata_reasons ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.masterdata_reasons_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 230 (class 1259 OID 158507)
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
-- TOC entry 231 (class 1259 OID 158514)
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
-- TOC entry 232 (class 1259 OID 158515)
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
                                         image_url text
);


ALTER TABLE public.service_catalogs OWNER TO postgres;

--
-- TOC entry 233 (class 1259 OID 158524)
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
-- TOC entry 234 (class 1259 OID 158525)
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
                                 image_url text
);


ALTER TABLE public.services OWNER TO postgres;

--
-- TOC entry 235 (class 1259 OID 158534)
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
-- TOC entry 236 (class 1259 OID 158535)
-- Name: technician_profiles; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.technician_profiles (
                                            id bigint NOT NULL,
                                            user_id bigint NOT NULL,
                                            employee_code character varying(50) NOT NULL,
                                            specialization character varying(150),
                                            experience_years smallint,
                                            joining_date date,
                                            availability_status character varying(20) DEFAULT 'available'::character varying NOT NULL
);


ALTER TABLE public.technician_profiles OWNER TO postgres;

--
-- TOC entry 237 (class 1259 OID 158539)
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
-- TOC entry 238 (class 1259 OID 158540)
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
                              deleted_at timestamp with time zone
);


ALTER TABLE public.users OWNER TO postgres;

--
-- TOC entry 239 (class 1259 OID 158548)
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
-- TOC entry 240 (class 1259 OID 158549)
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
                                 body character varying(100),
                                 build_date date,
                                 capacity_cc integer,
                                 cylinders integer,
                                 description text,
                                 drive_type character varying(100),
                                 engine character varying(150),
                                 front_rim_size character varying(30),
                                 front_tyre_load_rating integer,
                                 front_tyre_profile integer,
                                 front_tyre_width integer,
                                 fuel character varying(50),
                                 rear_rim_size character varying(30),
                                 rear_tyre_load_rating integer,
                                 rear_tyre_profile integer,
                                 rear_tyre_width integer,
                                 transmission character varying(100),
                                 vin character varying(50)
);


ALTER TABLE public.vehicles OWNER TO postgres;

--
-- TOC entry 241 (class 1259 OID 158557)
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
-- TOC entry 242 (class 1259 OID 158558)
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
-- TOC entry 243 (class 1259 OID 158563)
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
-- TOC entry 244 (class 1259 OID 158564)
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
-- TOC entry 245 (class 1259 OID 158569)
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
-- TOC entry 3641 (class 0 OID 158445)
-- Dependencies: 215
-- Data for Name: booking_assignments; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.booking_assignments (id, booking_id, technician_profile_id, assigned_by_manager_id, assigned_at, status, notes, started_at, completed_at, created_at, updated_at) FROM stdin;
1	1	1	1	2026-11-25 09:00:52.455794+05:30	in_progress	\N	2026-11-25 09:01:05.991448+05:30	\N	2026-11-25 09:00:52.455794+05:30	2026-11-25 09:01:05.993553+05:30
\.


--
-- TOC entry 3643 (class 0 OID 158455)
-- Dependencies: 217
-- Data for Name: booking_inspections; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.booking_inspections (id, booking_id, checklist_id, technician_profile_id, status, started_at, completed_at, created_at, updated_at, image_base64, result, technician_notes, checklist_item_id, booking_inspection_id, measurement_value, measurement_unit, overall_notes) FROM stdin;
\.


--
-- TOC entry 3645 (class 0 OID 158465)
-- Dependencies: 219
-- Data for Name: bookings; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.bookings (id, booking_reference, customer_id, vehicle_id, service_catalog_id, preferred_date, preferred_time, preferred_contact_method, customer_notes, manager_notes, booking_price, currency, status, created_at, updated_at, cancelled_at, completed_at, service_id, previous_scheduled_at, reschedule_reason, rescheduled_at) FROM stdin;
1	BK-20261125090025-256316	2	1	\N	2026-11-25	02:30 PM	phone	Routine maintenance	\N	2499.00	INR	in_progress	2026-11-25 09:00:25.959854+05:30	2026-11-25 09:01:05.992448+05:30	\N	\N	1	\N	\N	\N
\.


--
-- TOC entry 3647 (class 0 OID 158475)
-- Dependencies: 221
-- Data for Name: inspection_checklist_item_reasons; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.inspection_checklist_item_reasons (checklist_item_id, measurable, reason, units, id) FROM stdin;
1	t	No odometer	mm	1
5	f	Tyre puncture	\N	2
5	f	Change tyre	\N	3
5	f	Uneven tyre pressure	\N	4
5	f	Requires replacement	\N	5
6	f	Cables	\N	6
6	f	Hold-down hardware	\N	7
6	f	Not secured	\N	8
6	f	Suggest upgrade	\N	9
7	f	Horn missing	\N	10
7	f	Low battery	\N	11
7	f	Connection failed	\N	12
7	f	Requires replacement	\N	13
8	f	Lights missing	\N	14
8	f	Low battery	\N	15
8	f	Connection failed	\N	16
8	f	Requires replacement	\N	17
9	f	Low battery	\N	18
9	f	Connection failed	\N	19
9	f	Requires replacement	\N	20
10	f	Missing	\N	21
10	f	Replace the motor	\N	22
10	f	Switch not responding	\N	23
11	f	Low battery	\N	24
11	f	Connection failed	\N	25
11	f	Requires replacement	\N	26
12	f	Requires attention	\N	27
12	f	Clutch broken	\N	28
12	f	Suggest upgrade	\N	29
12	f	Recheck in 6 months	\N	30
13	f	Leaking	\N	31
13	f	Requires replacement	\N	32
13	f	Recheck in 6 months	\N	33
14	f	Requires adjustment	\N	34
14	f	Hose broken	\N	35
14	f	Brakes failed	\N	36
15	f	Replace light	\N	37
15	f	Fuse failed	\N	38
15	f	Connection broken	\N	39
16	f	Requires adjustment	\N	40
16	f	Replace light	\N	41
16	f	Fuse failed	\N	42
16	f	Connection broken	\N	43
17	f	Replace light	\N	44
17	f	Fuse failed	\N	45
17	f	Connection broken	\N	46
18	f	Contaminated	\N	47
18	f	Replace	\N	48
19	f	Coolant level low	\N	49
19	f	Coolant contaminated	\N	50
19	f	Cooling system leaks	\N	51
20	f	Below the minimum	\N	52
20	f	Requires top-up	\N	53
20	f	Flush and refill	\N	54
20	f	Contaminated	\N	55
21	f	Leaking	\N	56
21	f	Replace	\N	57
22	f	Replaced	\N	58
23	f	Requires replacement	\N	59
23	f	Recheck in 6 months	\N	60
24	f	Requires replacement	\N	61
24	f	Recheck in 6 months	\N	62
25	f	Contaminated	\N	63
25	f	Requires a flush	\N	64
25	f	Water in the fluid	\N	65
25	f	Requires replacement	\N	66
25	f	Below the minimum	\N	67
25	f	Requires top-up	\N	68
25	f	Requires brake-fluid flush and refill	\N	69
26	f	Worn; requires replacement	\N	70
26	f	Suggest upgrade	\N	71
26	f	Recheck in 6 months	\N	72
26	f	Urgent replacement	\N	73
27	f	Leaking	\N	74
27	f	Requires replacement	\N	75
27	f	Requires a flush	\N	76
28	f	Worn; requires replacement	\N	77
28	f	Suggest upgrade	\N	78
28	f	Recheck in 6 months	\N	79
28	f	Urgent replacement	\N	80
29	f	Oil leaks at the valve cover	\N	81
29	f	Oil pan	\N	82
29	f	Gaskets	\N	83
30	f	Worn; requires replacement	\N	84
30	f	Suggest upgrade	\N	85
30	f	Recheck in 6 months	\N	86
30	f	Urgent replacement	\N	87
31	f	Clamps	\N	88
31	f	Mountings missing	\N	89
31	f	Leaking	\N	90
31	f	Oxygen sensor failed	\N	91
32	f	Bolts missing	\N	92
33	f	Contaminated	\N	93
33	f	Requires a flush	\N	94
33	f	Low fluid	\N	95
33	f	Recheck in 6 months	\N	96
33	f	Suggest upgrade	\N	97
34	f	High-pressure hose leaking	\N	98
34	f	Low-pressure hose leaking	\N	99
34	f	Low level	\N	100
34	f	Fluid contaminated	\N	101
35	f	Recheck in 6 months	\N	102
35	f	Urgent upgrade	\N	103
35	f	Failed	\N	104
36	f	Worn; requires replacement	\N	105
36	f	Recheck in 6 months	\N	106
36	f	Suggest upgrade	\N	107
37	f	Worn; requires replacement	\N	108
37	f	Recheck in 6 months	\N	109
37	f	Suggest upgrade	\N	110
38	f	Leaking	\N	111
38	f	Boots torn	\N	112
38	f	Play in the steering rack	\N	113
38	f	Requires replacement	\N	114
39	f	Torn	\N	115
39	f	Missing	\N	116
39	f	Recheck in 6 months	\N	117
39	f	Suggest upgrading	\N	118
40	f	Play in the joint	\N	119
40	f	Requires replacement	\N	120
40	f	Joint knocking	\N	121
41	f	Check in 6 months	\N	122
41	f	Urgent replacement	\N	123
41	f	Knocking	\N	124
41	f	Bent	\N	125
42	f	Requires replacement	\N	126
42	f	Bolt loose	\N	127
42	f	Bolt missing	\N	128
42	f	Recheck in 6 months	\N	129
43	f	Play in the CV joint; replacement required	\N	130
43	f	Recheck in 6 months	\N	131
43	f	Boots torn	\N	132
43	f	Requires greasing	\N	133
44	f	Boots torn	\N	134
44	f	Boots missing	\N	135
44	f	Worn; requires replacement	\N	136
45	f	D-bushes worn	\N	137
45	f	Sway bar bent	\N	138
45	f	Requires replacement	\N	139
45	f	Recheck in 6 months	\N	140
46	f	Bushes require replacement	\N	141
46	f	Link knocking	\N	142
46	f	Bent; requires replacement	\N	143
47	f	Leaking	\N	144
47	f	Worn; requires replacement	\N	145
47	f	Suggest replacing	\N	146
47	f	Bolt missing	\N	147
47	f	Bent	\N	148
48	f	Bushes require replacement	\N	149
48	f	Mounts bent	\N	150
49	f	Torn	\N	151
49	f	Worn	\N	152
49	f	Requires replacement	\N	153
50	f	Worn; requires replacement	\N	154
50	f	Bolt loose and knocking	\N	155
50	f	Immediate upgrade required; bolt missing	\N	156
50	f	Bushes broken	\N	157
50	f	Bushes cracked	\N	158
51	f	Worn	\N	159
51	f	Requires replacement	\N	160
51	f	Play in the bearing	\N	161
52	f	Worn	\N	162
52	f	Requires replacement	\N	163
52	f	Missing	\N	164
52	f	Broken	\N	165
53	f	Worn	\N	166
53	f	Recheck in 6 months	\N	167
53	f	Rusted	\N	168
53	f	Requires replacement	\N	169
53	f	Spring seat requires replacement	\N	170
53	f	Spring insulator worn or missing	\N	171
53	f	Spring out of mount	\N	172
54	f	Bushes worn	\N	173
54	f	Bushes require replacement	\N	174
54	f	Bushes missing	\N	175
54	f	Control arm bent	\N	176
54	f	Upper ball joint worn	\N	177
55	f	Worn	\N	178
55	f	Requires replacement	\N	179
55	f	Missing	\N	180
55	f	Broken	\N	181
55	f	Boot torn	\N	182
55	f	Boot missing	\N	183
55	f	Requires greasing	\N	184
56	f	Bushes worn	\N	185
56	f	Bushes require replacement	\N	186
56	f	Bushes missing	\N	187
56	f	Control arm bent	\N	188
56	f	Upper ball joint worn	\N	189
57	f	Worn	\N	190
57	f	Requires replacement	\N	191
57	f	Missing	\N	192
57	f	Broken	\N	193
57	f	Boot torn	\N	194
57	f	Boot missing	\N	195
57	f	Requires greasing	\N	196
58	f	Worn	\N	197
58	f	Requires replacement	\N	198
58	f	Missing	\N	199
58	f	Broken	\N	200
58	f	Boot torn	\N	201
58	f	Boot missing	\N	202
58	f	Requires greasing	\N	203
58	f	Bushes worn	\N	204
58	f	Bushes require replacement	\N	205
58	f	Bushes missing	\N	206
58	f	Control arm bent	\N	207
58	f	Upper ball joint worn	\N	208
59	f	Bushes worn	\N	209
59	f	Bushes require replacement	\N	210
59	f	Bushes missing	\N	211
59	f	Control arm bent	\N	212
59	f	Upper ball joint worn	\N	213
60	f	Soft inside edge wear	\N	214
60	f	Requires replacement	\N	215
60	f	Tyres need rotation	\N	216
60	f	Near minimum thickness	\N	217
60	f	Tyres worn	\N	218
60	f	Tyres cracked	\N	219
61	f	Requires replacement	\N	220
61	f	Bolt loose	\N	221
61	f	Bolt missing	\N	222
61	f	Recheck in 6 months	\N	223
62	f	Play in the CV joint; replacement required	\N	224
62	f	Recheck in 6 months	\N	225
62	f	Boots torn	\N	226
62	f	Requires greasing	\N	227
63	f	Boots torn	\N	228
63	f	Boots missing	\N	229
63	f	Worn; requires replacement	\N	230
64	f	D-bushes worn	\N	231
64	f	Sway bar bent	\N	232
64	f	Requires replacement	\N	233
64	f	Recheck in 6 months	\N	234
65	f	Bushes require replacement	\N	235
65	f	Link knocking	\N	236
65	f	Bent; requires replacement	\N	237
66	f	Leaking	\N	238
66	f	Worn; requires replacement	\N	239
66	f	Suggest replacing	\N	240
66	f	Bolt missing	\N	241
66	f	Bent	\N	242
67	f	Torn	\N	243
67	f	Worn	\N	244
67	f	Requires replacement	\N	245
68	f	Bushes require replacement	\N	246
68	f	Mounts bent	\N	247
69	f	Worn; requires replacement	\N	248
69	f	Bolt loose and knocking	\N	249
69	f	Immediate upgrade required; bolt missing	\N	250
69	f	Bushes broken	\N	251
69	f	Bushes cracked	\N	252
70	f	Worn	\N	253
70	f	Requires replacement	\N	254
70	f	Play in the bearing	\N	255
71	f	Worn	\N	256
71	f	Requires replacement	\N	257
71	f	Missing	\N	258
71	f	Broken	\N	259
72	f	Worn	\N	260
72	f	Recheck in 6 months	\N	261
72	f	Rusted	\N	262
72	f	Requires replacement	\N	263
72	f	Spring seat requires replacement	\N	264
72	f	Spring insulator worn or missing	\N	265
72	f	Spring out of mount	\N	266
73	f	Bushes worn	\N	267
73	f	Bushes require replacement	\N	268
73	f	Bushes missing	\N	269
73	f	Control arm bent	\N	270
73	f	Upper ball joint worn	\N	271
74	f	Worn	\N	272
74	f	Requires replacement	\N	273
74	f	Missing	\N	274
74	f	Broken	\N	275
74	f	Boot torn	\N	276
74	f	Boot missing	\N	277
74	f	Requires greasing	\N	278
75	f	Bushes worn	\N	279
75	f	Bushes require replacement	\N	280
75	f	Bushes missing	\N	281
75	f	Control arm bent	\N	282
75	f	Upper ball joint worn	\N	283
76	f	Worn	\N	284
76	f	Requires replacement	\N	285
76	f	Missing	\N	286
76	f	Broken	\N	287
76	f	Boot torn	\N	288
76	f	Boot missing	\N	289
76	f	Requires greasing	\N	290
77	f	Worn	\N	291
77	f	Requires replacement	\N	292
77	f	Missing	\N	293
77	f	Broken	\N	294
77	f	Boot torn	\N	295
77	f	Boot missing	\N	296
77	f	Requires greasing	\N	297
77	f	Bushes worn	\N	298
77	f	Bushes require replacement	\N	299
77	f	Bushes missing	\N	300
77	f	Control arm bent	\N	301
77	f	Upper ball joint worn	\N	302
78	f	Bushes worn	\N	303
78	f	Bushes require replacement	\N	304
78	f	Bushes missing	\N	305
78	f	Control arm bent	\N	306
78	f	Upper ball joint worn	\N	307
79	f	Insulators missing	\N	308
79	f	Loose bolts	\N	309
79	f	Worn under pressure	\N	310
79	f	Bent in opposite direction	\N	311
79	f	Mount bushes broken	\N	312
80	f	Requires greasing	\N	313
81	f	Missing	\N	314
81	f	Worn	\N	315
81	f	Recheck in 6 months	\N	316
81	f	RH	\N	317
81	f	LH	\N	318
82	f	Loose bolts	\N	319
82	f	Torn bushes	\N	320
82	f	Upgrade to polyurethane bushes	\N	321
82	f	Requires greasing	\N	322
82	f	Bent	\N	323
82	f	Recheck in 6 months	\N	324
83	f	Loose bolts	\N	325
83	f	Wrong positioning	\N	326
83	f	Broken bolts	\N	327
83	f	Bent	\N	328
83	f	Recheck in 6 months	\N	329
84	f	Loose bolts	\N	330
84	f	Wrong positioning	\N	331
84	f	Broken bolts	\N	332
84	f	Bent	\N	333
84	f	Recheck in 6 months	\N	334
85	f	Rusted	\N	335
85	f	Requires rust proofing	\N	336
85	f	Chassis bent	\N	337
85	f	Requires urgent attention	\N	338
85	f	Bolts loose	\N	339
86	f	Worn; requires replacement	\N	340
86	f	Differential mount bolt missing	\N	341
87	f	Improper mounting	\N	342
87	f	Recheck in 6 months	\N	343
87	f	Replace	\N	344
88	f	Tow bar bent	\N	345
88	f	Loose bolts	\N	346
88	f	Tow bar noisy	\N	347
89	f	Spare-wheel holder stuck and not releasing	\N	348
89	f	Wheel failed	\N	349
90	f	RH	\N	350
90	f	LH	\N	351
90	f	Soft inside edge wear	\N	352
90	f	Soft outside edge wear	\N	353
90	f	Requires replacement	\N	354
90	f	Tyres need rotation	\N	355
90	f	Near minimum thickness	\N	356
90	f	Tyres worn	\N	357
90	f	Tyres cracked	\N	358
90	f	Recheck in 6 months	\N	359
90	f	Puncture leaking air	\N	360
91	f	Bent	\N	361
91	f	Leaking air	\N	362
91	f	Scratches	\N	363
91	f	Requires wheel balance	\N	364
91	f	Bolt missing	\N	365
92	f	Contaminated	\N	366
92	f	Requires a flush	\N	367
92	f	Water in the fluid	\N	368
92	f	Requires replacement	\N	369
92	f	Below the minimum	\N	370
92	f	Requires top-up	\N	371
92	f	Requires brake-fluid flush and refill	\N	372
93	f	Vacuum hose leaking	\N	373
93	f	Recheck in 6 months	\N	374
93	f	Requires replacement	\N	375
94	f	Leaking	\N	376
94	f	Requires replacement	\N	377
94	f	Hoses soft; require replacement	\N	378
95	f	Near minimum thickness	\N	379
95	f	Requires replacement	\N	380
95	f	Uneven wear	\N	381
95	f	Metal-to-metal contact	\N	382
97	f	Grooved; requires machining	\N	383
97	f	Near minimum thickness	\N	384
97	f	Requires replacement	\N	385
97	f	Uneven wear	\N	386
97	f	Metal-to-metal contact	\N	387
99	f	Leaking	\N	388
99	f	Piston seized	\N	389
99	f	Bolt missing	\N	390
99	f	Metal-to-metal contact	\N	391
100	f	Requires cleaning and greasing	\N	392
100	f	Boots torn	\N	393
100	f	Recheck in 6 months	\N	394
101	f	Missing	\N	395
101	f	Bent	\N	396
101	f	Recheck in 6 months	\N	397
102	f	Missing	\N	398
102	f	Mounting loose	\N	399
102	f	Recheck in 6 months	\N	400
102	f	Requires replacement	\N	401
103	f	Grooved; requires machining	\N	402
103	f	Near minimum thickness	\N	403
103	f	Requires replacement	\N	404
103	f	Uneven wear	\N	405
103	f	Metal-to-metal contact	\N	406
104	f	Near minimum thickness	\N	407
104	f	Requires replacement	\N	408
104	f	Uneven wear	\N	409
104	f	Metal-to-metal contact	\N	410
105	f	Springs missing	\N	411
105	f	Parts missing	\N	412
105	f	Requires replacement	\N	413
106	f	Leaking	\N	414
106	f	Requires replacement	\N	415
106	f	Boots torn	\N	416
107	f	Vacuum hose leaking	\N	417
107	f	Recheck in 6 months	\N	418
107	f	Requires replacement	\N	419
108	f	Leaking	\N	420
108	f	Requires replacement	\N	421
108	f	Hoses soft; require replacement	\N	422
109	f	Near minimum thickness	\N	423
109	f	Requires replacement	\N	424
109	f	Uneven wear	\N	425
109	f	Metal-to-metal contact	\N	426
111	f	Grooved; requires machining	\N	427
111	f	Near minimum thickness	\N	428
111	f	Requires replacement	\N	429
111	f	Uneven wear	\N	430
111	f	Metal-to-metal contact	\N	431
113	f	Leaking	\N	432
113	f	Piston seized	\N	433
113	f	Bolt missing	\N	434
113	f	Metal-to-metal contact	\N	435
114	f	Requires cleaning and greasing	\N	436
114	f	Boots torn	\N	437
114	f	Recheck in 6 months	\N	438
115	f	Missing	\N	439
115	f	Bent	\N	440
115	f	Recheck in 6 months	\N	441
116	f	Missing	\N	442
116	f	Mounting loose	\N	443
116	f	Recheck in 6 months	\N	444
116	f	Requires replacement	\N	445
117	f	Grooved; requires machining	\N	446
117	f	Near minimum thickness	\N	447
117	f	Requires replacement	\N	448
117	f	Uneven wear	\N	449
117	f	Metal-to-metal contact	\N	450
118	f	Near minimum thickness	\N	451
118	f	Requires replacement	\N	452
118	f	Uneven wear	\N	453
118	f	Metal-to-metal contact	\N	454
119	f	Springs missing	\N	455
119	f	Parts missing	\N	456
119	f	Requires replacement	\N	457
120	f	Leaking	\N	458
120	f	Requires replacement	\N	459
120	f	Boots torn	\N	460
121	f	Requires adjusting	\N	461
121	f	Worn; requires replacement	\N	462
96	t	RH pad thickness	mm	463
96	t	LH pad thickness	mm	464
98	t	RH rotor thickness	mm	465
98	t	LH rotor thickness	mm	466
98	t	Rotor diameter	mm	467
110	t	RH pad thickness	mm	468
110	t	LH pad thickness	mm	469
112	t	RH rotor thickness	mm	470
112	t	LH rotor thickness	mm	471
112	t	Rotor diameter	mm	472
\.


--
-- TOC entry 3648 (class 0 OID 158479)
-- Dependencies: 222
-- Data for Name: inspection_checklist_items; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.inspection_checklist_items (id, checklist_id, check_name, description, display_order, is_required, status, created_at, updated_at) FROM stdin;
1	1	Note mileage	\N	1	t	active	2026-11-25 11:08:21.384642+05:30	2026-11-25 11:08:21.384642+05:30
2	1	Engine lights	\N	1	t	active	2026-11-25 11:08:21.384642+05:30	2026-11-25 11:08:21.384642+05:30
3	1	ABS	\N	1	t	active	2026-11-25 11:08:21.384642+05:30	2026-11-25 11:08:21.384642+05:30
4	1	Airbag	\N	1	t	active	2026-11-25 11:08:21.384642+05:30	2026-11-25 11:08:21.384642+05:30
5	1	TPMS warnings	\N	1	t	active	2026-11-25 11:08:21.384642+05:30	2026-11-25 11:08:21.384642+05:30
6	1	Battery	\N	1	t	active	2026-11-25 11:08:21.384642+05:30	2026-11-25 11:08:21.384642+05:30
7	2	Test horn	\N	1	t	active	2026-11-25 11:09:08.964997+05:30	2026-11-25 11:09:08.964997+05:30
8	2	Hazard lights	\N	1	t	active	2026-11-25 11:09:08.964997+05:30	2026-11-25 11:09:08.964997+05:30
9	2	Power windows	\N	1	t	active	2026-11-25 11:09:08.964997+05:30	2026-11-25 11:09:08.964997+05:30
10	2	Mirrors	\N	1	t	active	2026-11-25 11:09:08.964997+05:30	2026-11-25 11:09:08.964997+05:30
11	2	Central locking system	\N	1	t	active	2026-11-25 11:09:08.964997+05:30	2026-11-25 11:09:08.964997+05:30
12	2	Clutch pedal free-play	\N	1	t	active	2026-11-25 11:09:08.964997+05:30	2026-11-25 11:09:08.964997+05:30
13	2	Brake pedal free-play	\N	1	t	active	2026-11-25 11:09:08.964997+05:30	2026-11-25 11:09:08.964997+05:30
14	2	Parking brake	\N	1	t	active	2026-11-25 11:09:08.964997+05:30	2026-11-25 11:09:08.964997+05:30
15	3	Front/rear lamps	\N	1	t	active	2026-11-25 11:09:35.729683+05:30	2026-11-25 11:09:35.729683+05:30
16	3	High/low beams	\N	1	t	active	2026-11-25 11:09:35.729683+05:30	2026-11-25 11:09:35.729683+05:30
17	3	Brake lights	\N	1	t	active	2026-11-25 11:09:35.729683+05:30	2026-11-25 11:09:35.729683+05:30
18	4	Engine oil	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
19	4	Coolant	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
20	4	Transmission fluid	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
21	4	Oil filter	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
22	4	Air filter	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
23	4	Cabin filter	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
24	4	Power steering fluid	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
25	4	Brake fluid	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
26	4	Engine belt	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
27	4	Radiator	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
28	4	Engine and transmission mounts	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
29	4	Engine	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
30	4	Spark plugs	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
31	4	Exhaust system	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
32	4	Skid plates and underbody shielding	\N	1	t	active	2026-11-25 11:10:09.018234+05:30	2026-11-25 11:10:09.018234+05:30
33	5	Steering fluid	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
34	5	Steering hoses	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
35	5	Steering fluid pump	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
36	5	Engine mounts	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
37	5	Transmission mounts	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
38	5	Steering rack	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
39	5	Steering rack bushes	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
40	5	Rack ends	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
41	5	Tie rod ends	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
42	5	Wheel bearings	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
43	5	CV joint	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
44	5	Drive shaft	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
45	5	Sway bar	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
46	5	Sway bar link	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
47	5	Shock absorber	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
48	5	Shock bushes	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
49	5	Dust boots	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
50	5	Strut top mount	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
51	5	Strut top bearings	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
52	5	Bump stop	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
53	5	Spring	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
54	5	Upper control arm	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
55	5	Upper ball joint	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
56	5	Lower control arm	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
57	5	Lower ball joint	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
58	5	Trailing arm	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
59	5	Radius rod arm	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
60	5	Front tyres	\N	1	t	active	2026-11-25 11:12:09.561889+05:30	2026-11-25 11:12:09.561889+05:30
61	6	Wheel bearings	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
62	6	CV joint	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
63	6	Drive shaft	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
64	6	Sway bar	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
65	6	Sway bar link	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
66	6	Shock absorber	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
67	6	Dust boots	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
68	6	Shock bushes	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
69	6	Strut top mount	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
70	6	Strut top bearings	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
71	6	Bump stop	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
72	6	Spring	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
73	6	Upper lateral control arm	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
74	6	Upper ball joint	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
75	6	Lower lateral control arm	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
76	6	Lower ball joint	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
77	6	Trailing arm	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
78	6	Radius rod arm	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
79	6	Leaf springs	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
80	6	Leaf spring front eye bolt	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
81	6	Bump stops	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
82	6	Leaf shackles	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
83	6	U-bolts	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
84	6	Pitman arm	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
85	6	Chassis frame	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
86	6	Differential mounting bushes	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
87	6	Hub assembly	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
88	6	Tow bar	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
89	6	Spare wheel holder	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
90	6	Rear tyres	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
91	6	Rear rims	\N	1	t	active	2026-11-25 11:13:06.206725+05:30	2026-11-25 11:13:06.206725+05:30
92	7	Brake fluid	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
93	7	Brake booster	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
94	7	Brake hoses	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
95	7	Brake pads	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
96	7	Brake pad/shoe thickness	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
97	7	Brake rotor disc	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
98	7	Rotor/drum thickness	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
99	7	Brake caliper	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
100	7	Caliper slide pins	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
101	7	Brake shims	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
102	7	ABS sensors	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
103	7	Brake drums	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
104	7	Brake shoes	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
105	7	Drum brake mechanism	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
106	7	Wheel cylinder	\N	1	t	active	2026-11-25 11:13:42.612216+05:30	2026-11-25 11:13:42.612216+05:30
107	8	Brake booster	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
108	8	Brake hoses	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
109	8	Brake pads	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
110	8	Brake pad/shoe thickness	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
111	8	Brake rotor disc	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
112	8	Rotor thickness	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
113	8	Brake caliper	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
114	8	Caliper slide pins	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
115	8	Brake shims	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
116	8	ABS sensors	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
117	8	Brake drums	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
118	8	Brake shoes	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
119	8	Drum brake mechanism	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
120	8	Wheel cylinder	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
121	8	Handbrake	\N	1	t	active	2026-11-25 11:14:57.060075+05:30	2026-11-25 11:14:57.060075+05:30
\.


--
-- TOC entry 3650 (class 0 OID 158490)
-- Dependencies: 224
-- Data for Name: inspection_checklists; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.inspection_checklists (id, name, status, created_at, updated_at, inspection_id) FROM stdin;
1	Dashboard Check	active	2026-11-25 11:06:02.068382+05:30	2026-11-25 11:06:02.068382+05:30	1
2	Controls & Electronics	active	2026-11-25 11:06:02.068382+05:30	2026-11-25 11:06:02.068382+05:30	1
3	Exterior & Lights Check	active	2026-11-25 11:06:02.068382+05:30	2026-11-25 11:06:02.068382+05:30	1
4	Under the Bonnet	active	2026-11-25 11:06:02.068382+05:30	2026-11-25 11:06:02.068382+05:30	1
5	Front Suspension	active	2026-11-25 11:06:02.068382+05:30	2026-11-25 11:06:02.068382+05:30	2
6	Rear Suspension	active	2026-11-25 11:06:02.068382+05:30	2026-11-25 11:06:02.068382+05:30	2
7	Front Brakes	active	2026-11-25 11:06:02.068382+05:30	2026-11-25 11:06:02.068382+05:30	2
8	Rear Brakes	active	2026-11-25 11:06:02.068382+05:30	2026-11-25 11:06:02.068382+05:30	2
\.


--
-- TOC entry 3673 (class 0 OID 158769)
-- Dependencies: 247
-- Data for Name: inspections; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.inspections (id, name) FROM stdin;
1	Periodic General Service
2	BSSC Brake Steering & Suspension Check
\.


--
-- TOC entry 3652 (class 0 OID 158497)
-- Dependencies: 226
-- Data for Name: manager_profiles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.manager_profiles (id, user_id, employee_code, designation, department, joining_date) FROM stdin;
1	3	MGR-001	Service Manager	Workshop	2026-01-15
\.


--
-- TOC entry 3654 (class 0 OID 158501)
-- Dependencies: 228
-- Data for Name: masterdata_reasons; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.masterdata_reasons (id, reasons) FROM stdin;
1	No odometer
2	Tyre puncture
3	Change tyre
4	Uneven tyre pressure
5	Requires replacement
6	Cables
7	Hold-down hardware
8	Not secured
9	Suggest upgrade
10	Horn missing
11	Low battery
12	Connection failed
13	Lights missing
14	Missing
15	Replace the motor
16	Switch not responding
17	Requires attention
18	Clutch broken
19	Recheck in 6 months
20	Leaking
21	Requires adjustment
22	Hose broken
23	Brakes failed
24	Replace light
25	Fuse failed
26	Connection broken
27	Contaminated
28	Replace
29	Coolant level low
30	Coolant contaminated
31	Cooling system leaks
32	Below the minimum
33	Requires top-up
34	Flush and refill
35	Replaced
36	Requires brake-fluid flush and refill
37	Worn; requires replacement
38	Urgent replacement
39	Requires a flush
40	Oil leaks at the valve cover
41	Oil pan
42	Gaskets
43	Clamps
44	Mountings missing
45	Oxygen sensor failed
46	Bolts missing
47	Low fluid
48	High-pressure hose leaking
49	Low-pressure hose leaking
50	Low level
51	Fluid contaminated
52	Urgent upgrade
53	Failed
54	Steering rack boots torn
55	Play in the steering rack
56	Torn
57	Suggest upgrading
58	Play in the joint
59	Joint knocking
60	Check in 6 months
61	Knocking
62	Bent
63	Play in the axle; RH/LH wheel-bearing replacement required
64	Bolt loose
65	Bolt missing
66	Play in the CV joint; replacement required
67	Boots torn
68	Requires greasing
69	Boots missing
71	D-bushes worn
72	Sway bar bent
73	Bushes require replacement
74	Link knocking
75	Bent; requires replacement
76	Suggest replacing
77	Mounts bent
78	Worn
79	Bolt loose and knocking
80	Immediate upgrade required; bolt missing
81	Bushes broken
82	Bushes cracked
83	Play in the bearing
84	Broken
85	Rusted
86	Spring seat requires replacement
87	Spring insulator worn or missing
88	Spring out of mount
89	Bushes worn
90	Bushes missing
91	Control arm bent
92	Upper ball joint worn
93	Boot torn
94	Boot missing
95	Soft inside
96	Tyres need rotation
97	Near minimum thickness
98	Tyres worn
99	Tyres cracked
100	Insulators missing
101	Loose bolts
102	Worn under pressure
103	Bent in opposite direction
104	Mount bushes broken
105	RH
106	LH
107	Torn bushes
108	Upgrade to polyurethane bushes
109	Wrong positioning
110	Broken bolts
111	Requires rust proofing
112	Chassis bent
113	Requires urgent attention
114	Bolts loose
115	Differential mount bolt missing
116	Improper mounting
117	Tow bar bent
118	Tow bar noisy
119	Spare-wheel holder stuck and not releasing
120	Wheel failed
121	Soft inside edge wear
122	Soft outside edge wear
123	Puncture leaking air
124	Leaking air
125	Scratches
126	Requires wheel balance
127	Water in the fluid
128	Vacuum hose leaking
129	Hoses soft; require replacement
130	Uneven wear
131	Metal-to-metal contact
132	Grooved; requires machining
133	Near minimum brake-pad or brake-shoe thickness
134	Piston seized
135	Caliper slide pin seized
136	Requires cleaning and greasing
137	Mounting loose
138	Springs missing
139	Parts missing
140	Requires adjusting
141	Handbrake worn
142	RH pad thickness
143	LH pad thickness
144	RH rotor thickness
145	LH rotor thickness
146	Rotor diameter
\.


--
-- TOC entry 3656 (class 0 OID 158507)
-- Dependencies: 230
-- Data for Name: roles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.roles (id, name, description, created_at, updated_at) FROM stdin;
1	customer	Customer account	2026-11-25 08:02:04.329901+05:30	2026-11-25 08:02:04.329901+05:30
2	manager	Workshop manager	2026-11-25 08:02:04.329901+05:30	2026-11-25 08:02:04.329901+05:30
3	technician	Vehicle service technician	2026-11-25 08:02:04.329901+05:30	2026-11-25 08:02:04.329901+05:30
\.


--
-- TOC entry 3658 (class 0 OID 158515)
-- Dependencies: 232
-- Data for Name: service_catalogs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.service_catalogs (id, name, description, package_price, currency, estimated_duration_minutes, status, created_at, updated_at, deleted_at, image_url) FROM stdin;
1	Standard Vehicle Maintenance Package	Routine maintenance for essential vehicle systems.	5499.00	INR	180	active	2026-11-25 09:00:00.505099+05:30	2026-11-25 09:00:00.505099+05:30	\N	\N
\.


--
-- TOC entry 3660 (class 0 OID 158525)
-- Dependencies: 234
-- Data for Name: services; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.services (id, service_catalog_id, name, description, estimated_duration_minutes, status, created_at, updated_at, deleted_at, is_individually_bookable, individual_price, image_url) FROM stdin;
1	1	Engine Oil and Oil Filter Replacement	Replace the engine oil and oil filter.	45	active	2026-11-25 09:00:00.505099+05:30	2026-11-25 09:00:00.505099+05:30	\N	t	2499.00	\N
2	1	Brake System Inspection	Inspect brake pads, discs, hoses and fluid.	40	active	2026-11-25 09:00:00.505099+05:30	2026-11-25 09:00:00.505099+05:30	\N	t	999.00	\N
3	1	Tyre and Wheel Inspection	Check tyre pressure, tread depth and wheel condition.	30	active	2026-11-25 09:00:00.505099+05:30	2026-11-25 09:00:00.505099+05:30	\N	t	699.00	\N
4	1	Battery Health Check	Check battery voltage, terminals and charging performance.	20	active	2026-11-25 09:00:00.505099+05:30	2026-11-25 09:00:00.505099+05:30	\N	t	499.00	\N
5	1	Fluid Level Inspection and Top-Up	Inspect and top up essential vehicle fluids.	25	active	2026-11-25 09:00:00.505099+05:30	2026-11-25 09:00:00.505099+05:30	\N	t	599.00	\N
6	1	Air Filter Inspection	Inspect the engine air filter and report its condition.	15	active	2026-11-25 09:00:00.505099+05:30	2026-11-25 09:00:00.505099+05:30	\N	t	399.00	\N
\.


--
-- TOC entry 3662 (class 0 OID 158535)
-- Dependencies: 236
-- Data for Name: technician_profiles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.technician_profiles (id, user_id, employee_code, specialization, experience_years, joining_date, availability_status) FROM stdin;
1	4	TECH-001	Engine repair	4	2026-01-15	available
\.


--
-- TOC entry 3664 (class 0 OID 158540)
-- Dependencies: 238
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (id, role_id, first_name, last_name, email, phone, password, status, created_at, updated_at, deleted_at) FROM stdin;
1	1	Asha	Rao	asha@example.com	9876543210	$2a$12$vNFsWH5OmeZ23ko0zbmZBeYIoxtoqB0gZuB1b/XPoj578BckozHpO	active	2026-11-25 08:05:44.17026+05:30	2026-11-25 08:05:44.17026+05:30	\N
2	1	Charan	Rao	customer@gmail.com	9876543211	$2a$12$72D5idYsIHWQ5s1fvg93je6sQOsk3wieM8ihJSQ6Dj2UlIw58nH3q	active	2026-11-25 08:07:01.758292+05:30	2026-11-25 08:07:01.758292+05:30	\N
3	2	Ravi	Kumar	manager@gmail.com	9876543212	$2a$12$UYYMv.NwKPD6CMGS3LJIDevT5p9m4ZgB3sZAZjsPPBfUXbHbaTmB.	active	2026-11-25 08:07:48.452736+05:30	2026-11-25 08:07:48.452736+05:30	\N
4	3	Neha	Shah	technician@gmail.com	9876543213	$2a$12$N/dt6yPCwl7Y4LHZQHVQFOd8PhPdcWbKTEWT8oD2Za23Q6kWAM.um	active	2026-11-25 08:08:31.965735+05:30	2026-11-25 08:08:31.965735+05:30	\N
\.


--
-- TOC entry 3666 (class 0 OID 158549)
-- Dependencies: 240
-- Data for Name: vehicles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.vehicles (id, customer_id, registration_number, registration_region, make, model, manufacturing_year, series, variant, colour, status, created_at, updated_at, deleted_at, body, build_date, capacity_cc, cylinders, description, drive_type, engine, front_rim_size, front_tyre_load_rating, front_tyre_profile, front_tyre_width, fuel, rear_rim_size, rear_tyre_load_rating, rear_tyre_profile, rear_tyre_width, transmission, vin) FROM stdin;
1	2	TS 07 X 7908	Telanagana	Toyota	Innova	2020	NA	Top Model	White	active	2026-11-25 08:59:26.338162+05:30	2026-11-25 08:59:26.338162+05:30	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N	\N
\.


--
-- TOC entry 3668 (class 0 OID 158558)
-- Dependencies: 242
-- Data for Name: workshop_job_events; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.workshop_job_events (id, actor_name, actor_user_id, new_stage, notes, occurred_at, previous_stage, type, job_id) FROM stdin;
1	manager@gmail.com	3	assigned	\N	2026-11-25 09:00:52.514143+05:30	\N	created	1
\.


--
-- TOC entry 3670 (class 0 OID 158564)
-- Dependencies: 244
-- Data for Name: workshop_jobs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.workshop_jobs (id, cancelled_at, checked_in_at, created_at, delivered_at, notes, promised_at, reference, stage, stage_entered_at, status, updated_at, version, booking_id, technician_profile_id) FROM stdin;
1	\N	\N	2026-11-25 09:00:52.504112+05:30	\N	\N	\N	JOB-0523f504-16c9-4d44-90a7-3b2db38b1cb9	assigned	2026-11-25 09:00:52.504112+05:30	active	2026-11-25 09:00:52.504112+05:30	0	1	1
\.


--
-- TOC entry 3680 (class 0 OID 0)
-- Dependencies: 216
-- Name: booking_assignments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.booking_assignments_id_seq', 1, true);


--
-- TOC entry 3681 (class 0 OID 0)
-- Dependencies: 218
-- Name: booking_inspections_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.booking_inspections_id_seq', 1, false);


--
-- TOC entry 3682 (class 0 OID 0)
-- Dependencies: 220
-- Name: bookings_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.bookings_id_seq', 1, true);


--
-- TOC entry 3683 (class 0 OID 0)
-- Dependencies: 248
-- Name: inspection_checklist_item_reasons_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.inspection_checklist_item_reasons_id_seq', 472, true);


--
-- TOC entry 3684 (class 0 OID 0)
-- Dependencies: 223
-- Name: inspection_checklist_items_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.inspection_checklist_items_id_seq', 121, true);


--
-- TOC entry 3685 (class 0 OID 0)
-- Dependencies: 225
-- Name: inspection_checklists_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.inspection_checklists_id_seq', 8, true);


--
-- TOC entry 3686 (class 0 OID 0)
-- Dependencies: 246
-- Name: inspections_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.inspections_id_seq', 2, true);


--
-- TOC entry 3687 (class 0 OID 0)
-- Dependencies: 227
-- Name: manager_profiles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.manager_profiles_id_seq', 1, true);


--
-- TOC entry 3688 (class 0 OID 0)
-- Dependencies: 229
-- Name: masterdata_reasons_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.masterdata_reasons_id_seq', 146, true);


--
-- TOC entry 3689 (class 0 OID 0)
-- Dependencies: 231
-- Name: roles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.roles_id_seq', 3, true);


--
-- TOC entry 3690 (class 0 OID 0)
-- Dependencies: 233
-- Name: service_catalogs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.service_catalogs_id_seq', 1, true);


--
-- TOC entry 3691 (class 0 OID 0)
-- Dependencies: 235
-- Name: services_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.services_id_seq', 6, true);


--
-- TOC entry 3692 (class 0 OID 0)
-- Dependencies: 237
-- Name: technician_profiles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.technician_profiles_id_seq', 1, true);


--
-- TOC entry 3693 (class 0 OID 0)
-- Dependencies: 239
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.users_id_seq', 4, true);


--
-- TOC entry 3694 (class 0 OID 0)
-- Dependencies: 241
-- Name: vehicles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.vehicles_id_seq', 1, true);


--
-- TOC entry 3695 (class 0 OID 0)
-- Dependencies: 243
-- Name: workshop_job_events_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.workshop_job_events_id_seq', 1, true);


--
-- TOC entry 3696 (class 0 OID 0)
-- Dependencies: 245
-- Name: workshop_jobs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.workshop_jobs_id_seq', 1, true);


--
-- TOC entry 3403 (class 2606 OID 158571)
-- Name: booking_assignments booking_assignments_booking_technician_unique; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_booking_technician_unique UNIQUE (booking_id, technician_profile_id);


--
-- TOC entry 3406 (class 2606 OID 158573)
-- Name: booking_assignments booking_assignments_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_pkey PRIMARY KEY (id);


--
-- TOC entry 3410 (class 2606 OID 158575)
-- Name: booking_inspections booking_inspections_booking_item_technician_unique; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_booking_item_technician_unique UNIQUE (booking_id, checklist_item_id, technician_profile_id);


--
-- TOC entry 3414 (class 2606 OID 158577)
-- Name: booking_inspections booking_inspections_parent_item_unique; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_parent_item_unique UNIQUE (booking_inspection_id, checklist_item_id);


--
-- TOC entry 3416 (class 2606 OID 158579)
-- Name: booking_inspections booking_inspections_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_pkey PRIMARY KEY (id);


--
-- TOC entry 3419 (class 2606 OID 158581)
-- Name: bookings bookings_booking_reference_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_booking_reference_key UNIQUE (booking_reference);


--
-- TOC entry 3422 (class 2606 OID 158583)
-- Name: bookings bookings_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_pkey PRIMARY KEY (id);


--
-- TOC entry 3427 (class 2606 OID 158804)
-- Name: inspection_checklist_item_reasons inspection_checklist_item_reasons_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklist_item_reasons
    ADD CONSTRAINT inspection_checklist_item_reasons_pkey PRIMARY KEY (id);


--
-- TOC entry 3430 (class 2606 OID 158587)
-- Name: inspection_checklist_items inspection_checklist_items_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklist_items
    ADD CONSTRAINT inspection_checklist_items_pkey PRIMARY KEY (id);


--
-- TOC entry 3432 (class 2606 OID 158589)
-- Name: inspection_checklists inspection_checklists_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklists
    ADD CONSTRAINT inspection_checklists_pkey PRIMARY KEY (id);


--
-- TOC entry 3472 (class 2606 OID 158773)
-- Name: inspections inspections_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspections
    ADD CONSTRAINT inspections_pkey PRIMARY KEY (id);


--
-- TOC entry 3434 (class 2606 OID 158591)
-- Name: manager_profiles manager_profiles_employee_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_employee_code_key UNIQUE (employee_code);


--
-- TOC entry 3436 (class 2606 OID 158593)
-- Name: manager_profiles manager_profiles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_pkey PRIMARY KEY (id);


--
-- TOC entry 3438 (class 2606 OID 158595)
-- Name: manager_profiles manager_profiles_user_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_user_id_key UNIQUE (user_id);


--
-- TOC entry 3441 (class 2606 OID 158597)
-- Name: masterdata_reasons masterdata_reasons_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.masterdata_reasons
    ADD CONSTRAINT masterdata_reasons_pkey PRIMARY KEY (id);


--
-- TOC entry 3443 (class 2606 OID 158599)
-- Name: roles roles_name_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_name_key UNIQUE (name);


--
-- TOC entry 3445 (class 2606 OID 158601)
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);


--
-- TOC entry 3447 (class 2606 OID 158603)
-- Name: service_catalogs service_catalogs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.service_catalogs
    ADD CONSTRAINT service_catalogs_pkey PRIMARY KEY (id);


--
-- TOC entry 3450 (class 2606 OID 158605)
-- Name: services services_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.services
    ADD CONSTRAINT services_pkey PRIMARY KEY (id);


--
-- TOC entry 3452 (class 2606 OID 158607)
-- Name: technician_profiles technician_profiles_employee_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_employee_code_key UNIQUE (employee_code);


--
-- TOC entry 3454 (class 2606 OID 158609)
-- Name: technician_profiles technician_profiles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_pkey PRIMARY KEY (id);


--
-- TOC entry 3456 (class 2606 OID 158611)
-- Name: technician_profiles technician_profiles_user_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_user_id_key UNIQUE (user_id);


--
-- TOC entry 3466 (class 2606 OID 158613)
-- Name: workshop_jobs uka446ggkxc735swvcdhhogoprs; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_jobs
    ADD CONSTRAINT uka446ggkxc735swvcdhhogoprs UNIQUE (booking_id);


--
-- TOC entry 3474 (class 2606 OID 158776)
-- Name: inspections uke8nw8qff7gbdsrujrgl4b378q; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspections
    ADD CONSTRAINT uke8nw8qff7gbdsrujrgl4b378q UNIQUE (name);


--
-- TOC entry 3468 (class 2606 OID 158615)
-- Name: workshop_jobs ukftpfi0uvoey4pcygpbp8cd4ww; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_jobs
    ADD CONSTRAINT ukftpfi0uvoey4pcygpbp8cd4ww UNIQUE (reference);


--
-- TOC entry 3458 (class 2606 OID 158617)
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- TOC entry 3462 (class 2606 OID 158619)
-- Name: vehicles vehicles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.vehicles
    ADD CONSTRAINT vehicles_pkey PRIMARY KEY (id);


--
-- TOC entry 3464 (class 2606 OID 158621)
-- Name: workshop_job_events workshop_job_events_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_job_events
    ADD CONSTRAINT workshop_job_events_pkey PRIMARY KEY (id);


--
-- TOC entry 3470 (class 2606 OID 158623)
-- Name: workshop_jobs workshop_jobs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_jobs
    ADD CONSTRAINT workshop_jobs_pkey PRIMARY KEY (id);


--
-- TOC entry 3401 (class 1259 OID 158624)
-- Name: booking_assignments_booking_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_assignments_booking_id_index ON public.booking_assignments USING btree (booking_id);


--
-- TOC entry 3404 (class 1259 OID 158625)
-- Name: booking_assignments_manager_profile_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_assignments_manager_profile_id_index ON public.booking_assignments USING btree (assigned_by_manager_id);


--
-- TOC entry 3407 (class 1259 OID 158626)
-- Name: booking_assignments_technician_profile_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_assignments_technician_profile_id_index ON public.booking_assignments USING btree (technician_profile_id);


--
-- TOC entry 3408 (class 1259 OID 158627)
-- Name: booking_inspections_booking_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_booking_id_index ON public.booking_inspections USING btree (booking_id);


--
-- TOC entry 3411 (class 1259 OID 158628)
-- Name: booking_inspections_checklist_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_checklist_id_index ON public.booking_inspections USING btree (checklist_id);


--
-- TOC entry 3412 (class 1259 OID 158629)
-- Name: booking_inspections_parent_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_parent_id_index ON public.booking_inspections USING btree (booking_inspection_id);


--
-- TOC entry 3417 (class 1259 OID 158630)
-- Name: booking_inspections_technician_profile_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX booking_inspections_technician_profile_id_index ON public.booking_inspections USING btree (technician_profile_id);


--
-- TOC entry 3420 (class 1259 OID 158631)
-- Name: bookings_customer_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_customer_id_index ON public.bookings USING btree (customer_id);


--
-- TOC entry 3423 (class 1259 OID 158632)
-- Name: bookings_service_catalog_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_service_catalog_id_index ON public.bookings USING btree (service_catalog_id);


--
-- TOC entry 3424 (class 1259 OID 158633)
-- Name: bookings_service_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_service_id_index ON public.bookings USING btree (service_id);


--
-- TOC entry 3425 (class 1259 OID 158634)
-- Name: bookings_vehicle_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX bookings_vehicle_id_index ON public.bookings USING btree (vehicle_id);


--
-- TOC entry 3428 (class 1259 OID 158635)
-- Name: inspection_checklist_items_checklist_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX inspection_checklist_items_checklist_id_index ON public.inspection_checklist_items USING btree (checklist_id);


--
-- TOC entry 3439 (class 1259 OID 158636)
-- Name: masterdata_reasons_name_uq; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX masterdata_reasons_name_uq ON public.masterdata_reasons USING btree (lower(btrim(reasons)));


--
-- TOC entry 3448 (class 1259 OID 158637)
-- Name: services_catalog_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX services_catalog_id_index ON public.services USING btree (service_catalog_id);


--
-- TOC entry 3459 (class 1259 OID 158638)
-- Name: users_role_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX users_role_id_index ON public.users USING btree (role_id);


--
-- TOC entry 3460 (class 1259 OID 158639)
-- Name: vehicles_customer_id_index; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX vehicles_customer_id_index ON public.vehicles USING btree (customer_id);


--
-- TOC entry 3475 (class 2606 OID 158640)
-- Name: booking_assignments booking_assignments_booking_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_booking_id_fk FOREIGN KEY (booking_id) REFERENCES public.bookings(id) ON DELETE CASCADE;


--
-- TOC entry 3476 (class 2606 OID 158645)
-- Name: booking_assignments booking_assignments_manager_profile_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_manager_profile_id_fk FOREIGN KEY (assigned_by_manager_id) REFERENCES public.manager_profiles(id) ON DELETE RESTRICT;


--
-- TOC entry 3477 (class 2606 OID 158650)
-- Name: booking_assignments booking_assignments_technician_profile_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_assignments
    ADD CONSTRAINT booking_assignments_technician_profile_id_fk FOREIGN KEY (technician_profile_id) REFERENCES public.technician_profiles(id) ON DELETE RESTRICT;


--
-- TOC entry 3478 (class 2606 OID 158655)
-- Name: booking_inspections booking_inspections_booking_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_booking_id_fk FOREIGN KEY (booking_id) REFERENCES public.bookings(id) ON DELETE CASCADE;


--
-- TOC entry 3479 (class 2606 OID 158660)
-- Name: booking_inspections booking_inspections_checklist_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_checklist_id_fk FOREIGN KEY (checklist_id) REFERENCES public.inspection_checklists(id) ON DELETE RESTRICT;


--
-- TOC entry 3480 (class 2606 OID 158665)
-- Name: booking_inspections booking_inspections_parent_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_parent_fk FOREIGN KEY (booking_inspection_id) REFERENCES public.booking_inspections(id) ON DELETE CASCADE;


--
-- TOC entry 3481 (class 2606 OID 158670)
-- Name: booking_inspections booking_inspections_technician_profile_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT booking_inspections_technician_profile_id_fk FOREIGN KEY (technician_profile_id) REFERENCES public.technician_profiles(id) ON DELETE RESTRICT;


--
-- TOC entry 3483 (class 2606 OID 158675)
-- Name: bookings bookings_customer_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_customer_id_fk FOREIGN KEY (customer_id) REFERENCES public.users(id) ON DELETE RESTRICT;


--
-- TOC entry 3484 (class 2606 OID 158680)
-- Name: bookings bookings_service_catalog_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_service_catalog_id_fk FOREIGN KEY (service_catalog_id) REFERENCES public.service_catalogs(id) ON DELETE RESTRICT;


--
-- TOC entry 3485 (class 2606 OID 158685)
-- Name: bookings bookings_service_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_service_id_fk FOREIGN KEY (service_id) REFERENCES public.services(id) ON DELETE RESTRICT;


--
-- TOC entry 3486 (class 2606 OID 158690)
-- Name: bookings bookings_vehicle_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bookings
    ADD CONSTRAINT bookings_vehicle_id_fk FOREIGN KEY (vehicle_id) REFERENCES public.vehicles(id) ON DELETE RESTRICT;


--
-- TOC entry 3496 (class 2606 OID 158695)
-- Name: workshop_jobs fk4aytnkg6ri13x9u5w67s57uvk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_jobs
    ADD CONSTRAINT fk4aytnkg6ri13x9u5w67s57uvk FOREIGN KEY (booking_id) REFERENCES public.bookings(id);


--
-- TOC entry 3495 (class 2606 OID 158700)
-- Name: workshop_job_events fkb1hg6ybmyrt46ob7bdflfvkt1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_job_events
    ADD CONSTRAINT fkb1hg6ybmyrt46ob7bdflfvkt1 FOREIGN KEY (job_id) REFERENCES public.workshop_jobs(id);


--
-- TOC entry 3482 (class 2606 OID 158705)
-- Name: booking_inspections fkbp9mc4lpnvae2xmu54jn24con; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.booking_inspections
    ADD CONSTRAINT fkbp9mc4lpnvae2xmu54jn24con FOREIGN KEY (checklist_item_id) REFERENCES public.inspection_checklist_items(id);


--
-- TOC entry 3497 (class 2606 OID 158710)
-- Name: workshop_jobs fkkufnaurxrgjclta0x3bnvjiu7; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_jobs
    ADD CONSTRAINT fkkufnaurxrgjclta0x3bnvjiu7 FOREIGN KEY (technician_profile_id) REFERENCES public.technician_profiles(id);


--
-- TOC entry 3489 (class 2606 OID 158783)
-- Name: inspection_checklists fkpc62wif8goqvil688j1aye1lt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklists
    ADD CONSTRAINT fkpc62wif8goqvil688j1aye1lt FOREIGN KEY (inspection_id) REFERENCES public.inspections(id);


--
-- TOC entry 3487 (class 2606 OID 158715)
-- Name: inspection_checklist_item_reasons inspection_checklist_item_reasons_checklist_item_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklist_item_reasons
    ADD CONSTRAINT inspection_checklist_item_reasons_checklist_item_id_fkey FOREIGN KEY (checklist_item_id) REFERENCES public.inspection_checklist_items(id) ON DELETE CASCADE;


--
-- TOC entry 3488 (class 2606 OID 158725)
-- Name: inspection_checklist_items inspection_checklist_items_checklist_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.inspection_checklist_items
    ADD CONSTRAINT inspection_checklist_items_checklist_id_fk FOREIGN KEY (checklist_id) REFERENCES public.inspection_checklists(id) ON DELETE RESTRICT;


--
-- TOC entry 3490 (class 2606 OID 158730)
-- Name: manager_profiles manager_profiles_user_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.manager_profiles
    ADD CONSTRAINT manager_profiles_user_id_fk FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE RESTRICT;


--
-- TOC entry 3491 (class 2606 OID 158735)
-- Name: services services_catalog_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.services
    ADD CONSTRAINT services_catalog_id_fk FOREIGN KEY (service_catalog_id) REFERENCES public.service_catalogs(id) ON DELETE RESTRICT;


--
-- TOC entry 3492 (class 2606 OID 158740)
-- Name: technician_profiles technician_profiles_user_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.technician_profiles
    ADD CONSTRAINT technician_profiles_user_id_fk FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE RESTRICT;


--
-- TOC entry 3493 (class 2606 OID 158745)
-- Name: users users_role_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_role_id_fk FOREIGN KEY (role_id) REFERENCES public.roles(id) ON DELETE RESTRICT;


--
-- TOC entry 3494 (class 2606 OID 158750)
-- Name: vehicles vehicles_customer_id_fk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.vehicles
    ADD CONSTRAINT vehicles_customer_id_fk FOREIGN KEY (customer_id) REFERENCES public.users(id) ON DELETE RESTRICT;


-- Completed on 2026-11-26 14:04:03 IST

--
-- PostgreSQL database dump complete
--

\unrestrict cP0sTRUQKIcFVkhC3vQXKCE1qo6kYhZAauJPKatrvNXSGdFrCLJXFTN9ukde4F2
