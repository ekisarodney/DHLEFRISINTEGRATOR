package com.dhl.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dhl.entity.InvoiceFailures;

public interface InvoiceFailuresRepo extends JpaRepository<InvoiceFailures, Long> {

	InvoiceFailures findByInternalInvoiceNoIgnoreCase(String internalInvoiceNo);
}
