package com.dhl.service;

import static com.dhl.config.Constants.CompanyfileType;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

import com.dhl.repo.T109ParsedInvoiceLineDetailsRepo;
import com.dhl.repo.T109ParsedInvoicesRepo;
import com.dhl.repo.T110ParsedInvoicesRepo;

public class InterfaceCodeResponses {

	private final String interfaceCode;
	private final Map<String, Object> invoiceContent;
	SimpleDateFormat datetimefmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	private T110ParsedInvoicesRepo t110ParsedInvoicesRepo;

	private T109ParsedInvoicesRepo t109ParsedInvoicesRepo;

	private T109ParsedInvoiceLineDetailsRepo t109ParsedInvoiceLineDetailsRepo;

	public InterfaceCodeResponses(String interfaceCode, Map<String, Object> invoiceContent,
			T110ParsedInvoicesRepo t110ParsedInvoicesRepo, T109ParsedInvoicesRepo t109ParsedInvoicesRepo,
			T109ParsedInvoiceLineDetailsRepo t109ParsedInvoiceLineDetailsRepo) {
		this.interfaceCode = interfaceCode;
		this.invoiceContent = invoiceContent;
		this.t109ParsedInvoicesRepo = t109ParsedInvoicesRepo;
		this.t109ParsedInvoiceLineDetailsRepo = t109ParsedInvoiceLineDetailsRepo;
		this.t110ParsedInvoicesRepo = t110ParsedInvoicesRepo;
	}

	public Map returnresponceforinterfacecode() {
		Map decodedcontent = null;
		Map<String, String> errorResponse = new HashMap<>();
		String fullrequestjsonstring = "{}";
		try {
			GetJSONString getjsonstring = new GetJSONString(invoiceContent, CompanyfileType, interfaceCode,
					t110ParsedInvoicesRepo, t109ParsedInvoicesRepo, t109ParsedInvoiceLineDetailsRepo);
			String invoicedetailjsonstring = getjsonstring.parseinvoicedetails();
			InterfaceCodesRequests interfacecode = null;
			switch (interfaceCode.toLowerCase()) {
			case "t101":
				interfacecode = new InterfaceCodesRequests("T101", invoicedetailjsonstring);
				fullrequestjsonstring = interfacecode.returnjsonforinterfacecode();
				break;
			case "t103":
				interfacecode = new InterfaceCodesRequests("T103", invoicedetailjsonstring);
				fullrequestjsonstring = interfacecode.returnjsonforinterfacecode();
				break;
			case "t109":
				interfacecode = new InterfaceCodesRequests("T109", invoicedetailjsonstring);
				fullrequestjsonstring = interfacecode.returnjsonforinterfacecode();
				break;
			case "t108":
				interfacecode = new InterfaceCodesRequests("T108", invoicedetailjsonstring);
				fullrequestjsonstring = interfacecode.returnjsonforinterfacecode();
				break;
			case "t110":
				interfacecode = new InterfaceCodesRequests("T110", invoicedetailjsonstring);
				fullrequestjsonstring = interfacecode.returnjsonforinterfacecode();
				break;
			case "t111":
				interfacecode = new InterfaceCodesRequests("T111", invoicedetailjsonstring);
				fullrequestjsonstring = interfacecode.returnjsonforinterfacecode();
				break;
			case "t110custom":
				interfacecode = new InterfaceCodesRequests("T110", invoicedetailjsonstring);
				fullrequestjsonstring = interfacecode.returnjsonforinterfacecode();
				break;
			case "t119":
				interfacecode = new InterfaceCodesRequests("T119", invoicedetailjsonstring);
				fullrequestjsonstring = interfacecode.returnjsonforinterfacecode();
				break;
			case "t144":
				interfacecode = new InterfaceCodesRequests("T144", invoicedetailjsonstring);
				fullrequestjsonstring = interfacecode.returnjsonforinterfacecode();
				break;
            case "t121":
                interfacecode = new InterfaceCodesRequests("T121", invoicedetailjsonstring);
                fullrequestjsonstring = interfacecode.returnjsonforinterfacecode();
                break;
			default:
				break;
			}
			Fiscalize fisc = new Fiscalize(fullrequestjsonstring);
			decodedcontent = fisc.post_JSON();

			return decodedcontent;
		} catch (Exception e) {
			e.printStackTrace();
			errorResponse.put("decodedString", "An Internal Error Occured. Contact Systems Designer");
			errorResponse.put("returnCode", "xx");
			errorResponse.put("returnMessage", e.toString());
			return errorResponse;
		}
	}
}