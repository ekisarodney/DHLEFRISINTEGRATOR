// Generated with g9.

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
@Table(name = "t109_parsed_invoices", indexes = {
		@Index(name = "t109_parsed_invoices_internal_invoice_no_IX", columnList = "internal_invoice_no", unique = true) })
public class T109ParsedInvoices implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(unique = true, nullable = false, precision = 19)
	private long id;
	@Column(name = "internal_invoice_no", unique = true, nullable = false, length = 256)
	private String internalInvoiceNo;
	@Column(name = "full_file_name", nullable = false)
	private String fullFileName;
	@Column(name = "anti_fake_code", length = 256)
	private String antiFakeCode;
	@Column(name = "device_no", nullable = false, length = 256)
	private String deviceNo;
	@Column(name = "invoice_id", length = 256)
	private String invoiceId;
	@Column(name = "invoice_industry_code", length = 256)
	private String invoiceIndustryCode;
	@Column(name = "invoice_kind", length = 256)
	private String invoiceKind;
	@Column(name = "invoice_no", length = 256)
	private String invoiceNo;
	@Column(name = "invoice_type", length = 256)
	private String invoiceType;
	@Column(name = "buyer_address", length = 256)
	private String buyerAddress;
	@Column(name = "buyer_legal_name", length = 256)
	private String buyerLegalName;
	@Column(name = "buyer_place_of_business", length = 256)
	private String buyerPlaceOfBusiness;
	@Column(name = "buyer_type", length = 256)
	private String buyerType;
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
	@Column(name = "issued_date", length = 256)
	private String issuedDate;
	@Column(name = "date_time_added", nullable = false)
	private LocalDateTime dateTimeAdded;
	@Column(name = "json_request", columnDefinition = "TEXT")
	private String jsonRequest;
	@Column(name = "json_response", columnDefinition = "TEXT")
	private String jsonResponse;
	@Column(name = "internal_invoice_type", length = 256)
	private String internalInvoiceType;
	@Column(length = 100)
	private String currency;
}