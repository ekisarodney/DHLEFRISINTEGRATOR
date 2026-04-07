package com.dhl.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dhl.entity.T109ParsedInvoices;

public interface T109ParsedInvoicesRepo extends JpaRepository<T109ParsedInvoices, Long> {

	T109ParsedInvoices findByInternalInvoiceNoIgnoreCase(String internalInvoiceNo);
}
