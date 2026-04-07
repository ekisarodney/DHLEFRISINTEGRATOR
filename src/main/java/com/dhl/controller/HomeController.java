package com.dhl.controller;

import static com.dhl.config.Constants.SystemPathtoInstallation;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.dhl.config.MailClient;
import com.dhl.repo.T109ParsedInvoiceLineDetailsRepo;
import com.dhl.repo.T109ParsedInvoicesRepo;
import com.dhl.repo.T110ParsedInvoicesRepo;
import com.dhl.service.InterfaceCodeResponses;

@Controller
@RequestMapping("/efris-integrator")
public class HomeController {
	@Autowired
	T110ParsedInvoicesRepo t110ParsedInvoicesRepo;

	@Autowired
	T109ParsedInvoicesRepo t109ParsedInvoicesRepo;

	@Autowired
	T109ParsedInvoiceLineDetailsRepo t109ParsedInvoiceLineDetailsRepo;

	@Autowired
	private MailClient mailclient;

	@RequestMapping(value = { "/" }, method = RequestMethod.GET)
	public String dashboardPage(Model model, HttpServletRequest request) {
		return "Efris Integrator Running!";
	}

	@RequestMapping(value = { "/test" }, method = RequestMethod.GET)
	public @ResponseBody String testDataReturned(Model model, HttpServletRequest request) {

		return "Efris Integrator Running!";
	}

	@RequestMapping(value = { "/checktin/{tin}" }, method = RequestMethod.GET)
	public @ResponseBody String checkTin(@PathVariable String tin) {
		if (!"".equals(tin)) {
			Map<String, Object> invoiceContent = new HashMap<>();
			Map<String, Object> Tablecontent = new HashMap<>();
			List<Map> tableRows = new ArrayList<>();

			Tablecontent.put("customerTIN", tin);
			tableRows.add(Tablecontent);
			invoiceContent.put("TableContent", tableRows);

			InterfaceCodeResponses interfacecode = new InterfaceCodeResponses("T119", invoiceContent,
					t110ParsedInvoicesRepo, t109ParsedInvoicesRepo, t109ParsedInvoiceLineDetailsRepo);
			Map decodedcontent2 = interfacecode.returnresponceforinterfacecode();
			if (decodedcontent2.get("returnCode").toString().contains("00")) {
				JSONObject myResponse = new JSONObject(decodedcontent2.get("decodedString").toString());
				JSONObject taxpayer = myResponse.getJSONObject("taxpayer");
				String Address = taxpayer.has("address") ? taxpayer.getString("address") : "";
				String LegalName = (taxpayer.has("legalName") ? taxpayer.getString("legalName") : "");
				String BusinessName = (taxpayer.has("businessName") ? taxpayer.getString("businessName") : "");
				String ContactNumber = (taxpayer.has("contactNumber") ? taxpayer.getString("contactNumber") : "");
				String NinBrn = (taxpayer.has("ninBrn") ? taxpayer.getString("ninBrn") : "");
				String ContactEmail = (taxpayer.has("contactEmail") ? taxpayer.getString("contactEmail") : "");

				String response = "--------------------------------------<br><br>"
						+ "<b style='color:green'>Verification Successful</b><br>" + "<b>Legal Name:</b> " + LegalName
						+ "<br>" + "<b>Business Name:</b> " + BusinessName + "<br>" + "<b>Contact Number:</b> "
						+ ContactNumber + "<br>" + "<b>Contact Email:</b> " + ContactEmail + "<br>" + "<b>Address:</b> "
						+ Address + "<br>" + "<b>NinBrn:</b> " + NinBrn + "<br><br>"
						+ "--------------------------------------<br>";
				return response;
			} else {
				String response = "--------------------------------------<br><br>"
						+ "<b style='color:red'>Verification Failed</b><br>" + "<b>Return Message:</b> "
						+ decodedcontent2.get("returnMessage").toString() + "<br><br>"
						+ "--------------------------------------<br>";
				return response;
			}
		} else {
			return "Please specify a tin in the url. E.g http://localhost:9992/checktin/<i>[tinnumber here]</i>";
		}
	}

	@RequestMapping(value = { "/testmail" }, method = RequestMethod.GET)
	public @ResponseBody String testmail() throws IOException {
		String[] recipients = { "ekisar@gmail.com" };
		mailclient.prepareAndSend(recipients, "Test Email", "This is a test email to confirm smtp working.", false);
		File attachment = new File(SystemPathtoInstallation + "/test.txt");
		attachment.createNewFile();
		mailclient.prepareAndSend(recipients, "Test Email",
				"This is a test email to confirm smtp working with attachments.", false, attachment, "test.txt");
		attachment.delete();
		return "done";
	}
}
