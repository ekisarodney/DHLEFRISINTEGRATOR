package com.dhl.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dhl.entity.T110ParsedInvoices;

public interface T110ParsedInvoicesRepo extends JpaRepository<T110ParsedInvoices, Long> {

	List<T110ParsedInvoices> findByApprovalStatusIgnoreCase(String approvalStatus);

	T110ParsedInvoices findByInternalInvoiceNoIgnoreCase(String originalinvoicenumber);

}