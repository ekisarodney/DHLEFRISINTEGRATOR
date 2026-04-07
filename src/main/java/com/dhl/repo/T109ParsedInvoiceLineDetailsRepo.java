package com.dhl.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dhl.entity.T109ParsedInvoiceLineDetails;

public interface T109ParsedInvoiceLineDetailsRepo extends JpaRepository<T109ParsedInvoiceLineDetails, Long> {

	List<T109ParsedInvoiceLineDetails> findByInternalInvoiceNoIgnoreCase(String internalInvoiceNo);

	List<T109ParsedInvoiceLineDetails> findByInternalInvoiceNoIgnoreCaseAndLineDescriptionLike(
			String originalinvoicenumber, String searchableLineDescription);
}
