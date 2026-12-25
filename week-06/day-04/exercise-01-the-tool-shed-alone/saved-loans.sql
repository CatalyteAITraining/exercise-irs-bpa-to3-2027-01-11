-- Supplied. The shed's database as version 1.0.0 left it: its tables, its loans, and Flyway's list of the migrations that have run.
-- ./saved-loans load puts it into the database toolshed. All of it is made up.
SET client_encoding = 'UTF8';
CREATE TABLE public.flyway_schema_history (
    installed_rank integer NOT NULL,
    version character varying(50),
    description character varying(200) NOT NULL,
    type character varying(20) NOT NULL,
    script character varying(1000) NOT NULL,
    checksum integer,
    installed_by character varying(100) NOT NULL,
    installed_on timestamp without time zone DEFAULT now() NOT NULL,
    execution_time integer NOT NULL,
    success boolean NOT NULL
);
CREATE TABLE public.loan (
    loan_id integer NOT NULL,
    tool_code text NOT NULL,
    member text NOT NULL,
    lent_on date NOT NULL,
    returned_on date,
    CONSTRAINT loan_check CHECK ((returned_on >= lent_on))
);
ALTER TABLE public.loan ALTER COLUMN loan_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.loan_loan_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);
CREATE TABLE public.tool (
    code text NOT NULL,
    name text NOT NULL
);
INSERT INTO public.flyway_schema_history VALUES (1, '1', 'tools and loans', 'SQL', 'V1__tools_and_loans.sql', -1880413930, 'postgres', '2026-11-19 09:12:04', 14, true);
INSERT INTO public.flyway_schema_history VALUES (2, '2', 'one open loan for a tool', 'SQL', 'V2__one_open_loan_for_a_tool.sql', 1268054822, 'postgres', '2026-11-19 09:12:04', 4, true);
INSERT INTO public.loan OVERRIDING SYSTEM VALUE VALUES (1, 'DRILL-1', 'M-104', '2026-11-20', '2026-11-23');
INSERT INTO public.loan OVERRIDING SYSTEM VALUE VALUES (2, 'LADDER-2', 'M-117', '2026-12-18', '2027-01-04');
INSERT INTO public.loan OVERRIDING SYSTEM VALUE VALUES (3, 'SAW-1', 'M-121', '2026-12-28', '2026-12-28');
INSERT INTO public.loan OVERRIDING SYSTEM VALUE VALUES (4, 'DRILL-1', 'M-117', '2027-01-15', '2027-01-30');
INSERT INTO public.loan OVERRIDING SYSTEM VALUE VALUES (5, 'SPADE-1', 'M-133', '2027-02-01', NULL);
INSERT INTO public.loan OVERRIDING SYSTEM VALUE VALUES (6, 'LADDER-1', 'M-104', '2027-02-12', '2027-02-13');
INSERT INTO public.loan OVERRIDING SYSTEM VALUE VALUES (7, 'DRILL-1', 'M-140', '2027-02-16', NULL);
INSERT INTO public.loan OVERRIDING SYSTEM VALUE VALUES (8, 'SAW-1', 'M-121', '2027-02-18', NULL);
INSERT INTO public.tool VALUES ('DRILL-1', 'Electric drill');
INSERT INTO public.tool VALUES ('LADDER-1', 'Ladder, 3 meters');
INSERT INTO public.tool VALUES ('LADDER-2', 'Ladder, 5 meters');
INSERT INTO public.tool VALUES ('SAW-1', 'Hand saw');
INSERT INTO public.tool VALUES ('SPADE-1', 'Garden spade');
SELECT pg_catalog.setval('public.loan_loan_id_seq', 10, true);
ALTER TABLE ONLY public.flyway_schema_history
    ADD CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank);
ALTER TABLE ONLY public.loan
    ADD CONSTRAINT loan_pkey PRIMARY KEY (loan_id);
ALTER TABLE ONLY public.tool
    ADD CONSTRAINT tool_pkey PRIMARY KEY (code);
CREATE INDEX flyway_schema_history_s_idx ON public.flyway_schema_history USING btree (success);
CREATE UNIQUE INDEX loan_open_once ON public.loan USING btree (tool_code) WHERE (returned_on IS NULL);
ALTER TABLE ONLY public.loan
    ADD CONSTRAINT loan_tool_code_fkey FOREIGN KEY (tool_code) REFERENCES public.tool(code);
