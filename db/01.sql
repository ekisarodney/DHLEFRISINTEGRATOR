CREATE TABLE IF NOT EXISTS invoice_failures
(
    id bigserial NOT NULL,
    internal_invoice_no character varying(256) COLLATE pg_catalog."default" NOT NULL,
    internal_invoice_type character varying(256) COLLATE pg_catalog."default",
    reason_for_failure character varying(256) COLLATE pg_catalog."default" NOT NULL,
    json_request text COLLATE pg_catalog."default" NOT NULL,
    json_response text COLLATE pg_catalog."default" NOT NULL,
    date_time_added timestamp with time zone DEFAULT now() NOT NULL,
    status character varying(256) COLLATE pg_catalog."default" DEFAULT 'pending'::character varying NOT NULL,
    date_time_corrected timestamp without time zone,
    CONSTRAINT invoice_failures_pkey PRIMARY KEY (id),
    CONSTRAINT invoice_failures_internal_invoice_no_key UNIQUE (internal_invoice_no)
);

CREATE TABLE IF NOT EXISTS t110_parsed_invoices
(
    id bigserial NOT NULL,
    internal_invoice_no character varying(256) COLLATE pg_catalog."default" NOT NULL,
    full_file_name text COLLATE pg_catalog."default" NOT NULL,
    original_internal_invoice_no character varying(256) COLLATE pg_catalog."default" NOT NULL,
    reference_number character varying(256) COLLATE pg_catalog."default" NOT NULL,
    invoice_json_request text COLLATE pg_catalog."default" NOT NULL,
    invoice_json_response text COLLATE pg_catalog."default" NOT NULL,
    currency character varying(100) COLLATE pg_catalog."default" NOT NULL,
    date_time_added timestamp with time zone DEFAULT now(),
    approval_status character varying(256) COLLATE pg_catalog."default" DEFAULT 'submitted'::character varying,
    credit_note_json_response text COLLATE pg_catalog."default",
    credit_note_json_request text COLLATE pg_catalog."default",
    invoice_no character varying(256) COLLATE pg_catalog."default",
    anti_fake_code character varying(256) COLLATE pg_catalog."default",
    device_no character varying(256) COLLATE pg_catalog."default",
    invoice_id character varying(256) COLLATE pg_catalog."default",
    invoice_type character varying(256) COLLATE pg_catalog."default",
    gross_amount character varying(256) COLLATE pg_catalog."default",
    item_count character varying(256) COLLATE pg_catalog."default",
    net_amount character varying(256) COLLATE pg_catalog."default",
    qr_code text COLLATE pg_catalog."default",
    tax_amount character varying(256) COLLATE pg_catalog."default",
    date_time_approved timestamp with time zone,
    CONSTRAINT t110_parsed_invoices_pkey PRIMARY KEY (id),
    CONSTRAINT t110_parsed_invoices_internal_invoice_no_key UNIQUE (internal_invoice_no)
);

CREATE TABLE IF NOT EXISTS t109_parsed_invoice_line_details
(
    id bigserial NOT NULL,
    internal_invoice_no character varying(256) COLLATE pg_catalog."default" NOT NULL,
    line_number character varying(256) COLLATE pg_catalog."default" NOT NULL,
    line_description character varying(256) COLLATE pg_catalog."default" NOT NULL,
    date_time_added timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT t109_parsed_invoice_line_details_pkey PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS t109_parsed_invoices
(
    id bigserial NOT NULL,
    internal_invoice_no character varying(256) COLLATE pg_catalog."default" NOT NULL,
    full_file_name text COLLATE pg_catalog."default" NOT NULL,
    anti_fake_code character varying(256) COLLATE pg_catalog."default",
    device_no character varying(256) COLLATE pg_catalog."default" NOT NULL,
    invoice_id character varying(256) COLLATE pg_catalog."default",
    invoice_industry_code character varying(256) COLLATE pg_catalog."default",
    invoice_kind character varying(256) COLLATE pg_catalog."default",
    invoice_no character varying(256) COLLATE pg_catalog."default",
    invoice_type character varying(256) COLLATE pg_catalog."default",
    buyer_address character varying(256) COLLATE pg_catalog."default",
    buyer_legal_name character varying(256) COLLATE pg_catalog."default",
    buyer_place_of_business character varying(256) COLLATE pg_catalog."default",
    buyer_type character varying(256) COLLATE pg_catalog."default",
    gross_amount character varying(256) COLLATE pg_catalog."default",
    item_count character varying(256) COLLATE pg_catalog."default",
    net_amount character varying(256) COLLATE pg_catalog."default",
    qr_code text COLLATE pg_catalog."default",
    tax_amount character varying(256) COLLATE pg_catalog."default",
    issued_date character varying(256) COLLATE pg_catalog."default",
    date_time_added timestamp with time zone DEFAULT now() NOT NULL,
    json_request text COLLATE pg_catalog."default" NOT NULL,
    json_response text COLLATE pg_catalog."default" NOT NULL,
    internal_invoice_type character varying(256) COLLATE pg_catalog."default",
    currency character varying(100) COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT t109_parsed_invoices_pkey PRIMARY KEY (id),
    CONSTRAINT t109_parsed_invoices_internal_invoice_no_key UNIQUE (internal_invoice_no)
);