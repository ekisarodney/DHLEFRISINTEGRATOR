// Generated with g9.

package com.dhl.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Table(name = "t109_parsed_invoice_line_details")
@Data
public class T109ParsedInvoiceLineDetails implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(unique = true, nullable = false, precision = 19)
	private long id;
	@Column(name = "internal_invoice_no", nullable = false, length = 256)
	private String internalInvoiceNo;
	@Column(name = "line_number", nullable = false, length = 256)
	private String lineNumber;
	@Column(name = "line_description", nullable = false, length = 512)
	private String lineDescription;
	@Column(name = "date_time_added", nullable = false)
	private LocalDateTime dateTimeAdded;
	@Column(name = "gross_amount", length = 256)
	private String grossAmount;
}
