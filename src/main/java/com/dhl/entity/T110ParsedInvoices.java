package com.dhl.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import lombok.Data;

@Data
@Entity
@Table(name = "t110_parsed_invoices", indexes = {
		@Index(name = "t110_parsed_invoices_internal_invoice_no_IX", columnList = "internal_invoice_no", unique = true) })
public class T110ParsedInvoices implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(unique = true, nullable = false, precision = 19)
	private long id;
	@Column(name = "internal_invoice_no", unique = true, nullable = false, length = 256)
	private String internalInvoiceNo;
	@Column(name = "full_file_name", nullable = false)
	private String fullFileName;
	@Column(name = "original_internal_invoice_no", nullable = false, length = 256)
	private String originalInternalInvoiceNo;
	@Column(name = "reference_number", nullable = false, length = 256)
	private String referenceNumber;
	@Column(name = "invoice_json_request", columnDefinition = "TEXT")
	private String invoiceJsonRequest;
	@Column(name = "invoice_json_response", columnDefinition = "TEXT")
	private String invoiceJsonResponse;
	@Column(length = 100)
	private String currency;
	@Column(name = "date_time_added")
	private LocalDateTime dateTimeAdded;
	@Column(name = "approval_status", length = 256)
	private String approvalStatus;
	@Column(name = "credit_note_json_response", columnDefinition = "TEXT")
	private String creditNoteJsonResponse;
	@Column(name = "credit_note_json_request", columnDefinition = "TEXT")
	private String creditNoteJsonRequest;
	@Column(name = "invoice_no", length = 256)
	private String invoiceNo;
	@Column(name = "anti_fake_code", length = 256)
	private String antiFakeCode;
	@Column(name = "device_no", length = 256)
	private String deviceNo;
	@Column(name = "invoice_id", length = 256)
	private String invoiceId;
	@Column(name = "invoice_type", length = 256)
	private String invoiceType;
	@Column(name = "gross_amount", length = 256)
	private String grossAmount;
	@Column(name = "item_count", length = 256)
	private String itemCount;
	@Column(name = "net_amount", length = 256)
	private String netAmount;
	@Column(name = "qr_code", columnDefinition = "TEXT")
	private String qrCode;
	@Column(name = "tax_amount", length = 256)
	private String taxAmount;
	@Column(name = "date_time_approved")
	private LocalDateTime dateTimeApproved;
}