// Generated with g9.

package com.dhl.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name = "invoice_failures", indexes = {
		@Index(name = "invoice_failures_internal_invoice_no_IX", columnList = "internal_invoice_no", unique = true) })
public class InvoiceFailures implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(unique = true, nullable = false, precision = 19)
	private long id;
	@Column(name = "internal_invoice_no", unique = true, nullable = false, length = 256)
	private String internalInvoiceNo;
	@Column(name = "internal_invoice_type", length = 256)
	private String internalInvoiceType;
	@Column(name = "reason_for_failure", nullable = false, length = 256)
	private String reasonForFailure;
	@Column(name = "json_request", columnDefinition = "TEXT")
	private String jsonRequest;
	@Column(name = "json_response", columnDefinition = "TEXT")
	private String jsonResponse;
	@Column(name = "date_time_added", nullable = false)
	private LocalDateTime dateTimeAdded;
	@Column(nullable = false, length = 256)
	private String status;
	@Column(name = "date_time_corrected")
	private LocalDateTime dateTimeCorrected;
}
