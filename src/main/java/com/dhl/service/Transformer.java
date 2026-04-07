package com.dhl.service;

import static com.dhl.config.Constants.ClientAddress;
import static com.dhl.config.Constants.ClientLegalName;
import static com.dhl.config.Constants.CompanyfileType;
import static com.dhl.config.Constants.SystemPathtoInstallation;
import static com.dhl.config.Constants.linenumberidentifierandlinenumberstore;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dhl.entity.InvoiceFailures;
import com.dhl.entity.T109ParsedInvoiceLineDetails;
import com.dhl.entity.T109ParsedInvoices;
import com.dhl.entity.T110ParsedInvoices;
import com.dhl.repo.InvoiceFailuresRepo;
import com.dhl.repo.T109ParsedInvoiceLineDetailsRepo;
import com.dhl.repo.T109ParsedInvoicesRepo;
import com.dhl.repo.T110ParsedInvoicesRepo;

@Component
public class Transformer {

	SimpleDateFormat datefmt = new SimpleDateFormat("yyyy-MM-dd");

	@Autowired
	T110ParsedInvoicesRepo t110ParsedInvoicesRepo;

	@Autowired
	T109ParsedInvoicesRepo t109ParsedInvoicesRepo;

	@Autowired
	T109ParsedInvoiceLineDetailsRepo t109ParsedInvoiceLineDetailsRepo;

	@Autowired
	InvoiceFailuresRepo invoiceFailuresRepo;

	public Map transform(String filePath) {
		Map<String, String> errorResponse = new HashMap<>();
		String filename = new File(filePath).getName();
		String invoicecurrtype = "";
		String[] extension = filename.split("\\.");
		if (extension.length > 0 && CompanyfileType.equals(extension[extension.length - 1].toLowerCase())) {
			try {
				Boolean filealreadyfiscalized = checkIfFileAlreadyFiscalized(filename);
				if (filealreadyfiscalized) {
					Map<String, String> decodedResponse = new HashMap<>();
					decodedResponse.put("filename", filename);
					decodedResponse.put("invoicecurrtype", "");
					decodedResponse.put("decodedString", "An Error Occured");
					decodedResponse.put("returnCode", "ignore");
					decodedResponse.put("returnMessage", "File already exists");
					return decodedResponse;
				}
				ParseFile parser = new ParseFile(filePath);
				Map<String, Object> invoiceContent = parser.parsefiletojson();
				InterfaceCodeResponses interfacecode = new InterfaceCodeResponses("T103", invoiceContent,
						t110ParsedInvoicesRepo, t109ParsedInvoicesRepo, t109ParsedInvoiceLineDetailsRepo);
				Map decodedcontent = interfacecode.returnresponceforinterfacecode();
				decodedcontent.put("filename", filename);
				decodedcontent.put("invoicecurrtype", invoiceContent.get("invoicetype").toString().toLowerCase());
				Map decodedcontent2 = null;

				if (!decodedcontent.get("returnCode").toString().contains("xx")) {
					invoicecurrtype = invoiceContent.get("invoicetype").toString().toLowerCase();
					Boolean Tingiven = (Boolean) invoiceContent.get("Tingiven");
					if ((!"".equals(invoicecurrtype)
							&& (invoicecurrtype.contains("regular") || invoicecurrtype.contains("duty")
									|| invoicecurrtype.contains("cash") || invoicecurrtype.contains("debit")))) {
						if (Tingiven == true) {
							interfacecode = new InterfaceCodeResponses("T119", invoiceContent, t110ParsedInvoicesRepo,
									t109ParsedInvoicesRepo, t109ParsedInvoiceLineDetailsRepo);
							decodedcontent2 = interfacecode.returnresponceforinterfacecode();
							if (decodedcontent2.get("returnCode").toString().contains("00")) {
								JSONObject myResponse = new JSONObject(decodedcontent2.get("decodedString").toString());
								JSONObject taxpayer = myResponse.getJSONObject("taxpayer");
								ClientAddress = taxpayer.getString("address");
								ClientLegalName = taxpayer.getString("legalName");
								interfacecode = new InterfaceCodeResponses("T109", invoiceContent,
										t110ParsedInvoicesRepo, t109ParsedInvoicesRepo,
										t109ParsedInvoiceLineDetailsRepo);
								decodedcontent2 = interfacecode.returnresponceforinterfacecode();
								File myFile = new File(filePath);
								System.out.println(decodedcontent2);
								if ("2253".equals(decodedcontent2.get("returnCode").toString())) {
									Pattern p = Pattern.compile("\\b[(]*[0-9]{9,15}[)]*\\b");
									Matcher m = p.matcher(decodedcontent2.get("returnMessage").toString());
									if (m.find()) {
										String invoiveNum = m.group(0).trim();
										invoiveNum = invoiveNum.replace("(", "");
										invoiveNum = invoiveNum.replace(")", "");
										Map<String, Object> Filecontent2 = new HashMap<>();
										Filecontent2.put("originalInvoiceId", "");
										Filecontent2.put("originalInvoiceNo", invoiveNum);
										interfacecode = new InterfaceCodeResponses("T108", Filecontent2,
												t110ParsedInvoicesRepo, t109ParsedInvoicesRepo,
												t109ParsedInvoiceLineDetailsRepo);
										decodedcontent2 = interfacecode.returnresponceforinterfacecode();
										if ("00".equals(decodedcontent2.get("returnCode").toString())) {
											savet109parsedinvoice(decodedcontent2, invoiceContent, invoicecurrtype,
													filename);
											String[] Dateadded = datefmt.format(new Date()).split("-");
											String desktopPath = SystemPathtoInstallation + "/backup/IBS/originals/"
													+ Dateadded[2] + "_" + Dateadded[1] + "_" + Dateadded[0];
											if (invoicecurrtype.contains("duty")) {
												desktopPath = SystemPathtoInstallation + "/backup/IAS/originals/"
														+ Dateadded[2] + "_" + Dateadded[1] + "_" + Dateadded[0];
											}
											desktopPath = desktopPath.replace("\\", "/");
											File directory = new File(desktopPath);
											if (!directory.exists()) {
												directory.mkdir();
											}
											String src = SystemPathtoInstallation + "/input/" + filename;
											String dir = desktopPath;
											Path source = Paths.get(src);
											Path newDir = Paths.get(dir);
											Files.move(source, newDir.resolve(source.getFileName()),
													StandardCopyOption.REPLACE_EXISTING);
										}
									} else {
										T109ParsedInvoices results = t109ParsedInvoicesRepo
												.findByInternalInvoiceNoIgnoreCase(
														filename.split("\\.")[0].toLowerCase());
										if (results != null) {
											String invoiveNum = results.getInvoiceNo();
											Map<String, Object> Filecontent2 = new HashMap<>();
											Filecontent2.put("originalInvoiceId", "");
											Filecontent2.put("originalInvoiceNo", invoiveNum);
											interfacecode = new InterfaceCodeResponses("T108", Filecontent2,
													t110ParsedInvoicesRepo, t109ParsedInvoicesRepo,
													t109ParsedInvoiceLineDetailsRepo);
											decodedcontent2 = interfacecode.returnresponceforinterfacecode();
											if ("00".equals(decodedcontent2.get("returnCode").toString())) {
												savet109parsedinvoice(decodedcontent2, invoiceContent, invoicecurrtype,
														filename);
												String[] Dateadded = datefmt.format(new Date()).split("-");
												String desktopPath = SystemPathtoInstallation + "/backup/IBS/originals/"
														+ Dateadded[2] + "_" + Dateadded[1] + "_" + Dateadded[0];
												if (invoicecurrtype.contains("duty")) {
													desktopPath = SystemPathtoInstallation + "/backup/IAS/originals/"
															+ Dateadded[2] + "_" + Dateadded[1] + "_" + Dateadded[0];
												}
												desktopPath = desktopPath.replace("\\", "/");
												File directory = new File(desktopPath);
												if (!directory.exists()) {
													directory.mkdir();
												}
												String src = SystemPathtoInstallation + "/input/" + filename;
												String dir = desktopPath;
												Path source = Paths.get(src);
												Path newDir = Paths.get(dir);
												Files.move(source, newDir.resolve(source.getFileName()),
														StandardCopyOption.REPLACE_EXISTING);
											}
										} else {
											String src = SystemPathtoInstallation + "/input/" + filename;
											String dir = SystemPathtoInstallation + "/failedinput";
											Path source = Paths.get(src);
											Path newDir = Paths.get(dir);
											Files.move(source, newDir.resolve(source.getFileName()),
													StandardCopyOption.REPLACE_EXISTING);
										}
									}
								} else if (!"00".equals(decodedcontent2.get("returnCode").toString())) {
									String src = SystemPathtoInstallation + "/input/" + filename;
									String dir = SystemPathtoInstallation + "/failedinput";
									Path source = Paths.get(src);
									Path newDir = Paths.get(dir);
									Files.move(source, newDir.resolve(source.getFileName()),
											StandardCopyOption.REPLACE_EXISTING);
								} else {
									savet109parsedinvoice(decodedcontent2, invoiceContent, invoicecurrtype, filename);
									String[] Dateadded = datefmt.format(new Date()).split("-");
									String desktopPath = SystemPathtoInstallation + "/backup/IBS/originals/"
											+ Dateadded[2] + "_" + Dateadded[1] + "_" + Dateadded[0];
									if (invoicecurrtype.contains("duty")) {
										desktopPath = SystemPathtoInstallation + "/backup/IAS/originals/" + Dateadded[2]
												+ "_" + Dateadded[1] + "_" + Dateadded[0];
									}
									desktopPath = desktopPath.replace("\\", "/");
									File directory = new File(desktopPath);
									if (!directory.exists()) {
										directory.mkdir();
									}
									String src = SystemPathtoInstallation + "/input/" + filename;
									String dir = desktopPath;
									Path source = Paths.get(src);
									Path newDir = Paths.get(dir);
									Files.move(source, newDir.resolve(source.getFileName()),
											StandardCopyOption.REPLACE_EXISTING);
								}
							} else {
								String src = SystemPathtoInstallation + "/input/" + filename;
								String dir = SystemPathtoInstallation + "/failedinput";
								Path source = Paths.get(src);
								Path newDir = Paths.get(dir);
								Files.move(source, newDir.resolve(source.getFileName()),
										StandardCopyOption.REPLACE_EXISTING);
							}
						} else {
							String src = SystemPathtoInstallation + "/input/" + filename;
							String dir = SystemPathtoInstallation + "/failedinput";
							Path source = Paths.get(src);
							Path newDir = Paths.get(dir);
							Files.move(source, newDir.resolve(source.getFileName()),
									StandardCopyOption.REPLACE_EXISTING);
							Map<String, String> decodedResponse = new HashMap<>();
							decodedResponse.put("decodedString", "An Error Occured");
							decodedResponse.put("returnCode", "xx");
							decodedResponse.put("returnMessage", "Customer TIN Not Given");
							decodedcontent2 = decodedResponse;
						}
						decodedcontent2.put("filename", filename);
						decodedcontent2.put("invoicecurrtype", invoicecurrtype);

						System.out.println(decodedcontent2);
						return decodedcontent2;
					} else if (!"".equals(invoicecurrtype) && (invoicecurrtype.contains("credit"))) {
						interfacecode = new InterfaceCodeResponses("T110", invoiceContent, t110ParsedInvoicesRepo,
								t109ParsedInvoicesRepo, t109ParsedInvoiceLineDetailsRepo);
						decodedcontent2 = interfacecode.returnresponceforinterfacecode();
						File myFile = new File(filePath);
						if (!"00".equals(decodedcontent2.get("returnCode").toString())) {
							String src = SystemPathtoInstallation + "/input/" + filename;
							String dir = SystemPathtoInstallation + "/failedinput";
							Path source = Paths.get(src);
							Path newDir = Paths.get(dir);
							Files.move(source, newDir.resolve(source.getFileName()),
									StandardCopyOption.REPLACE_EXISTING);
						} else {
							savet110parsedinvoice(decodedcontent2, invoiceContent, filename, invoicecurrtype);
							String[] Dateadded = datefmt.format(new Date()).split("-");
							String desktopPath = SystemPathtoInstallation + "/backup/IAS/originals/" + Dateadded[2]
									+ "_" + Dateadded[1] + "_" + Dateadded[0];
							desktopPath = desktopPath.replace("\\", "/");
							File directory = new File(desktopPath);
							if (!directory.exists()) {
								directory.mkdir();
							}
							String src = SystemPathtoInstallation + "/input/" + filename;
							String dir = desktopPath;
							Path source = Paths.get(src);
							Path newDir = Paths.get(dir);
							Files.move(source, newDir.resolve(source.getFileName()),
									StandardCopyOption.REPLACE_EXISTING);
						}
						decodedcontent2.put("filename", filename);
						decodedcontent2.put("invoicecurrtype", invoicecurrtype);
						return decodedcontent2;
					} else {
						Map<String, String> decodedResponse = new HashMap<>();
						decodedResponse.put("decodedString", "An Error Occured");
						decodedResponse.put("returnCode", "xx");
						decodedResponse.put("returnMessage",
								"Wrong Invoice Type Passed. Please Fiscalize only Regular Invoices, Debit Notes and Credit Notes");
						decodedResponse.put("filename", filename);
						decodedResponse.put("invoicecurrtype", invoicecurrtype);
						decodedcontent2 = decodedResponse;
					}
				} else {
					return decodedcontent;
				}
			} catch (Exception e) {
				e.printStackTrace();
				errorResponse.put("decodedString", "An Internal Error Occured. Contact Systems Designer");
				errorResponse.put("returnCode", "xx");
				errorResponse.put("returnMessage", e.toString());
				errorResponse.put("filename", filename);
				errorResponse.put("invoicecurrtype", invoicecurrtype);
				return errorResponse;
			}
		}
		errorResponse.put("decodedString", "An Internal Error Occured. Contact Systems Designer");
		errorResponse.put("returnCode", "xx");
		errorResponse.put("returnMessage", "Invalid File Type used. Please use only pdf format files");
		return errorResponse;
	}

	private Boolean checkIfFileAlreadyFiscalized(String filename) {

		String[] Dateadded = datefmt.format(new Date()).split("-");
		String desktopPath = SystemPathtoInstallation + "/backup/originals/" + Dateadded[2] + "_" + Dateadded[1] + "_"
				+ Dateadded[0];
		desktopPath = desktopPath.replace("\\", "/");
		File directory = new File(desktopPath);
		if (!directory.exists()) {
			return false;
		}
		File f = new File(desktopPath + "/" + filename);
		if (f.exists()) {
			String src = SystemPathtoInstallation + "/input/" + filename;
			File input = new File(src);
			input.delete();
			return true;
		}
		return false;
	}

	private void savet109parsedinvoice(Map decodedcontent, Map invoiceContent, String invoicecurrtype,
			String filename) {

		List<Map> rows = (ArrayList) invoiceContent.get("TableContent");
		String internal_invoice_no = rows.get(0).get("dhl_invce_no").toString();
		String JSONrequest = decodedcontent.get("jsonrequest").toString();
		String JSONresponse = decodedcontent.get("jsonresponse").toString();
		String JSONcontent = decodedcontent.get("decodedString").toString();
		JSONObject myResponse = new JSONObject(JSONcontent);
		JSONObject basicInformation = myResponse.getJSONObject("basicInformation");
		JSONObject buyerDetails = myResponse.getJSONObject("buyerDetails");
		JSONObject summary = myResponse.getJSONObject("summary");
		String internalinvoicetype = "ibs";
		if (invoicecurrtype.contains("duty")) {
			internalinvoicetype = "ias";
		}
		String antifakeCode = basicInformation.getString("antifakeCode");
		String deviceNo = basicInformation.getString("deviceNo");
		String invoiceId = basicInformation.getString("invoiceId");
		String invoiceIndustryCode = basicInformation.getString("invoiceIndustryCode");
		String invoiceKind = basicInformation.getString("invoiceKind");
		String invoiceNo = basicInformation.getString("invoiceNo");
		String currency = basicInformation.getString("currency");
		String invoiceType = basicInformation.getString("invoiceType");
		String timeStamp = basicInformation.getString("issuedDate");
		String buyerAddress = buyerDetails.getString("buyerAddress");
		String buyerLegalName = buyerDetails.getString("buyerLegalName");
		String buyerPlaceOfBusi = (buyerDetails.has("buyerPlaceOfBusi") ? buyerDetails.getString("buyerPlaceOfBusi")
				: buyerAddress);
		String buyerType = buyerDetails.getString("buyerType");
		String grossAmount = summary.getString("grossAmount");
		String itemCount = summary.getString("itemCount");
		String netAmount = summary.getString("netAmount");
		String qrCode = summary.getString("qrCode");
		String taxAmount = summary.getString("taxAmount");

		T109ParsedInvoices t109Invoice = t109ParsedInvoicesRepo.findByInternalInvoiceNoIgnoreCase(internal_invoice_no);
		if (t109Invoice == null) {
			T109ParsedInvoices invoice = new T109ParsedInvoices();
			invoice.setFullFileName(filename);
			invoice.setAntiFakeCode(antifakeCode);
			invoice.setBuyerAddress(buyerAddress);
			invoice.setBuyerLegalName(buyerLegalName);
			invoice.setBuyerPlaceOfBusiness(buyerPlaceOfBusi);
			invoice.setBuyerType(buyerType);
			invoice.setIssuedDate(timeStamp);
			invoice.setDateTimeAdded(LocalDateTime.now());
			invoice.setDeviceNo(deviceNo);
			invoice.setInternalInvoiceNo(internal_invoice_no);
			invoice.setGrossAmount(grossAmount);
			invoice.setInvoiceId(invoiceId);
			invoice.setInvoiceIndustryCode(invoiceIndustryCode);
			invoice.setInvoiceKind(invoiceKind);
			invoice.setInvoiceNo(invoiceNo);
			invoice.setInvoiceType(invoiceType);
			invoice.setItemCount(itemCount);
			invoice.setNetAmount(netAmount);
			invoice.setQrCode(qrCode);
			invoice.setTaxAmount(taxAmount);
			invoice.setJsonRequest(JSONrequest);
			invoice.setJsonResponse(JSONresponse);
			invoice.setCurrency(currency);
			invoice.setInternalInvoiceType(internalinvoicetype);
			t109ParsedInvoicesRepo.save(invoice);
		}
		List<T109ParsedInvoiceLineDetails> lineDetails = t109ParsedInvoiceLineDetailsRepo
				.findByInternalInvoiceNoIgnoreCase(internal_invoice_no);

		if (lineDetails.size() > 0) {
			for (T109ParsedInvoiceLineDetails lineDetail : lineDetails) {
				t109ParsedInvoiceLineDetailsRepo.delete(lineDetail);
			}
		}
		if (linenumberidentifierandlinenumberstore.size() > 0) {
			for (HashMap<String, String> mapdetail : linenumberidentifierandlinenumberstore) {
				T109ParsedInvoiceLineDetails details = new T109ParsedInvoiceLineDetails();
				details.setLineDescription(mapdetail.get("lineDescription"));
				details.setDateTimeAdded(LocalDateTime.now());
				details.setInternalInvoiceNo(internal_invoice_no);
				details.setLineNumber(mapdetail.get("lineNumber"));
				details.setGrossAmount(mapdetail.get("grossAmount"));
				t109ParsedInvoiceLineDetailsRepo.save(details);
			}
			linenumberidentifierandlinenumberstore = new ArrayList<>();
		}

		InvoiceFailures resultsfailure = invoiceFailuresRepo.findByInternalInvoiceNoIgnoreCase(internal_invoice_no);
		if (resultsfailure != null) {
			resultsfailure.setStatus("Corrected");
			resultsfailure.setDateTimeCorrected(LocalDateTime.now());
			invoiceFailuresRepo.save(resultsfailure);

			String[] Dateadded = resultsfailure.getDateTimeAdded().toString().split("T")[0].split("-");
			File tempFile = new File(SystemPathtoInstallation + "/backup/"
					+ (internalinvoicetype == "ibs" ? "IBS/" : "IAS/") + "failures/" + Dateadded[2] + "_" + Dateadded[1]
					+ "_" + Dateadded[0] + "/" + resultsfailure.getInternalInvoiceNo() + ".txt_error.json");
			if (tempFile.exists()) {
				tempFile.delete();
			}
			File tempFile2 = new File(
					SystemPathtoInstallation + "/failedinput/" + resultsfailure.getInternalInvoiceNo() + ".txt");
			if (tempFile2.exists()) {
				tempFile2.delete();
			}
			File tempFile3 = new File(
					SystemPathtoInstallation + "/output/" + (internalinvoicetype == "ibs" ? "IBS/" : "IAS/")
							+ resultsfailure.getInternalInvoiceNo() + ".txt_error.json");
			if (tempFile3.exists()) {
				tempFile3.delete();
			}

		}
	}

	private void savet110parsedinvoice(Map decodedcontent, Map invoiceContent, String filename,
			String invoicecurrtype) {
		List<Map> rows = (ArrayList) invoiceContent.get("TableContent");
		String currency = rows.get(0).get("bll_crncy_cd").toString();
		String internalInvoiceNo = rows.get(0).get("dhl_invce_no").toString();
		String originalInternalInvoiceNo = rows.get(0).get("orig_dhl_invce_no").toString();
		String JSONrequest = decodedcontent.get("jsonrequest").toString();
		String JSONresponse = decodedcontent.get("jsonresponse").toString();
		String JSONcontent = decodedcontent.get("decodedString").toString();
		JSONObject myResponse = new JSONObject(JSONcontent);
		String referenceNo = myResponse.getString("referenceNo");
		String internalinvoicetype = "ibs";
		if (invoicecurrtype.contains("duty")) {
			internalinvoicetype = "ias";
		}

		T110ParsedInvoices t110Invoices = t110ParsedInvoicesRepo.findByInternalInvoiceNoIgnoreCase(internalInvoiceNo);
		if (t110Invoices == null) {
			T110ParsedInvoices invoice = new T110ParsedInvoices();
			invoice.setDateTimeAdded(LocalDateTime.now());
			invoice.setFullFileName(filename);
			invoice.setInternalInvoiceNo(internalInvoiceNo);
			invoice.setOriginalInternalInvoiceNo(originalInternalInvoiceNo);
			invoice.setReferenceNumber(referenceNo);
			invoice.setApprovalStatus("submitted");
			invoice.setCreditNoteJsonRequest(JSONrequest);
			invoice.setCreditNoteJsonResponse(JSONresponse);
			invoice.setCurrency(currency);
			invoice.setInvoiceJsonRequest(JSONrequest);
			invoice.setInvoiceJsonResponse(JSONresponse);
			t110ParsedInvoicesRepo.save(invoice);
		}
		InvoiceFailures resultsfailure = invoiceFailuresRepo.findByInternalInvoiceNoIgnoreCase(internalInvoiceNo);
		if (resultsfailure != null) {
			resultsfailure.setStatus("Corrected");
			resultsfailure.setDateTimeCorrected(LocalDateTime.now());
			invoiceFailuresRepo.save(resultsfailure);

			String[] Dateadded = resultsfailure.getDateTimeAdded().toString().split("T")[0].split("-");
			File tempFile = new File(SystemPathtoInstallation + "/backup/"
					+ (internalinvoicetype == "ibs" ? "IBS/" : "IAS/") + "failures/" + Dateadded[2] + "_" + Dateadded[1]
					+ "_" + Dateadded[0] + "/" + resultsfailure.getInternalInvoiceNo() + ".txt_error.json");
			if (tempFile.exists()) {
				tempFile.delete();
			}
			File tempFile2 = new File(
					SystemPathtoInstallation + "/failedinput/" + resultsfailure.getInternalInvoiceNo() + ".txt");
			if (tempFile2.exists()) {
				tempFile2.delete();
			}
			File tempFile3 = new File(
					SystemPathtoInstallation + "/output/" + (internalinvoicetype == "ibs" ? "IBS/" : "IAS/")
							+ resultsfailure.getInternalInvoiceNo() + ".txt_error.json");
			if (tempFile3.exists()) {
				tempFile3.delete();
			}
		}
	}
}
