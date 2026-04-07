package com.dhl.service;

import static com.dhl.config.Constants.SystemPathtoInstallation;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.dhl.config.MailClient;
import com.dhl.config.SftpConfig;
import com.dhl.entity.InvoiceFailures;
import com.dhl.entity.T109ParsedInvoices;
import com.dhl.entity.T110ParsedInvoices;
import com.dhl.repo.InvoiceFailuresRepo;
import com.dhl.repo.T109ParsedInvoiceLineDetailsRepo;
import com.dhl.repo.T109ParsedInvoicesRepo;
import com.dhl.repo.T110ParsedInvoicesRepo;

@Component
public class BackgroundTasks {

	@Autowired
	private SftpConfig.UploadGatewayIas gatewayIas;

	@Autowired
	private SftpConfig.UploadGatewayIbs gatewayIbs;

	@Autowired
	T110ParsedInvoicesRepo t110ParsedInvoicesRepo;

	@Autowired
	T109ParsedInvoicesRepo t109ParsedInvoicesRepo;

	@Autowired
	T109ParsedInvoiceLineDetailsRepo t109ParsedInvoiceLineDetailsRepo;

	@Autowired
	InvoiceFailuresRepo invoiceFailuresRepo;

	@Autowired
	private MailClient mailclient;

	String[] recipients = { "ekisar@gmail.com", "herbert.musasizi@dhl.com", "Doreen.Nyega@dhl.com",
			"Darwesh.Maggid@dhl.co.tz" };

	SimpleDateFormat datetimefmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	SimpleDateFormat datetimefmtura = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
	SimpleDateFormat datefmt = new SimpleDateFormat("yyyy-MM-dd");
	DecimalFormat dt2 = new DecimalFormat("#.##");

	@Scheduled(cron = "0/59 * * * * *")
	public void checkCreditNoteApprovalStatus() {
		Map<String, Object> Filecontent = new HashMap<>();
		Map<String, Object> Invoicecontent = new HashMap<>();
		try {
			String referencenumber = "";
			List<T110ParsedInvoices> results = t110ParsedInvoicesRepo.findByApprovalStatusIgnoreCase("submitted");
			if (results.size() > 0) {
				System.out.println("Started Search for approved credit notes");
				for (T110ParsedInvoices invoice : results) {
					Filecontent.put("referenceNo", invoice.getReferenceNumber());
					InterfaceCodeResponses interfacecode = new InterfaceCodeResponses("T111", Filecontent,
							t110ParsedInvoicesRepo, t109ParsedInvoicesRepo, t109ParsedInvoiceLineDetailsRepo);
					Map decodedcontent = interfacecode.returnresponceforinterfacecode();
					if ("00".equals(decodedcontent.get("returnCode").toString())) {
						String JSONcontent = decodedcontent.get("decodedString").toString();
						JSONObject myResponse = new JSONObject(JSONcontent);
						JSONArray records = myResponse.getJSONArray("records");
						System.out.print(records.toString());
						int approved = 0;
						int rejected = 0;
						int voided = 0;
						int submitted = 0;
						String invoiceId = "";
						String invoiceNumber = "";
						for (int counter = 0; counter < records.length(); counter++) {
							JSONObject obj = records.getJSONObject(counter);
							try {
								invoiceId = (obj.has("id") ? obj.getString("id") : invoiceId);
								invoiceNumber = (obj.has("invoiceNo") ? obj.getString("invoiceNo") : invoiceNumber);
								if ("102".equals(obj.getString("approveStatus"))) {
									submitted++;
									break;
								} else if ("101".equals(obj.getString("approveStatus"))) {
									approved++;
								} else if ("103".equals(obj.getString("approveStatus"))) {
									rejected++;
								} else if ("104".equals(obj.getString("approveStatus"))) {
									voided++;
								}
							} catch (Exception e) {
								e.printStackTrace();
								System.out.println(e.toString());
								continue;
							}
						}
						if (submitted > 0) {
							continue;
						} else {
							if ("".equals(invoiceNumber)) {
								if (rejected > approved && rejected > voided) {
									invoice.setApprovalStatus("Rejected");
									t110ParsedInvoicesRepo.save(invoice);
								} else if (voided > approved && voided > rejected) {
									invoice.setApprovalStatus("Voided");
									t110ParsedInvoicesRepo.save(invoice);
								}
								continue;
							}
							Map<String, Object> Filecontent2 = new HashMap<>();
							Filecontent2.put("originalInvoiceId", invoiceId);
							Filecontent2.put("originalInvoiceNo", invoiceNumber);

							interfacecode = new InterfaceCodeResponses("T108", Filecontent2, t110ParsedInvoicesRepo,
									t109ParsedInvoicesRepo, t109ParsedInvoiceLineDetailsRepo);
							Map decodedcontent2 = interfacecode.returnresponceforinterfacecode();
							if ("00".equals(decodedcontent2.get("returnCode").toString())) {
								savet110parsedinvoice(decodedcontent2, invoice.getInternalInvoiceNo(), "credit",
										invoice);

								T109ParsedInvoices originalInvoiceDetails = t109ParsedInvoicesRepo
										.findByInternalInvoiceNoIgnoreCase(invoice.getOriginalInternalInvoiceNo());

								JSONcontent = decodedcontent2.get("decodedString").toString();
								String fileName = invoice.getFullFileName();
								try {
									String desktopPath = SystemPathtoInstallation + "/output";
									FileWriter fw = new FileWriter(desktopPath
											+ (originalInvoiceDetails.getInternalInvoiceType() == "ibs" ? "\\IBS\\"
													: "\\IAS\\")
											+ fileName + "_success.json");
									fw.write(JSONcontent);
									fw.close();
									File myFile = new File(desktopPath
											+ (originalInvoiceDetails.getInternalInvoiceType() == "ibs" ? "\\IBS\\"
													: "\\IAS\\")
											+ fileName + "_success.json");

									if (originalInvoiceDetails.getInternalInvoiceType() == "ibs") {
										gatewayIbs.upload(myFile);
									} else {
										gatewayIas.upload(myFile);
									}

									String[] Dateadded = invoice.getDateTimeAdded().toString().split("T")[0].split("-");
									String backupdesktopPath = SystemPathtoInstallation + "/backup/"
											+ (originalInvoiceDetails.getInternalInvoiceType() == "ibs" ? "IBS/"
													: "IAS/")
											+ "successes/" + Dateadded[2] + "_" + Dateadded[1] + "_" + Dateadded[0];
									backupdesktopPath = backupdesktopPath.replace("\\", "/");
									File directory = new File(backupdesktopPath);
									if (!directory.exists()) {
										directory.mkdir();
									}
									String src = SystemPathtoInstallation + "/output/"
											+ (originalInvoiceDetails.getInternalInvoiceType() == "ibs" ? "IBS/"
													: "IAS/")
											+ fileName;
									String dir = backupdesktopPath;
									Path source = Paths.get(src);
									Path newDir = Paths.get(dir);
									Files.move(source, newDir.resolve(source.getFileName()),
											StandardCopyOption.REPLACE_EXISTING);
								} catch (Exception e) {
									e.printStackTrace();
								}
							} else {
								if (rejected > approved && rejected > voided) {
									invoice.setApprovalStatus("Rejected");
								} else if (voided > approved && voided > rejected) {
									invoice.setApprovalStatus("Voided");
								}
								t110ParsedInvoicesRepo.save(invoice);
							}
						}
					}
				}
			} else {
				System.out.println("No Credit notes left with status submitted.");
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println(e);
		}
	}

	private void savet110parsedinvoice(Map decodedcontent, String internalInvoiceNo, String invoicecurrtype,
			T110ParsedInvoices invoice) throws ParseException {
		String JSONrequest = decodedcontent.get("jsonrequest").toString();
		String JSONresponse = decodedcontent.get("jsonresponse").toString();
		String JSONcontent = decodedcontent.get("decodedString").toString();
		String internalinvoicetype = "ibs";
		if (invoicecurrtype.contains("duty")) {
			internalinvoicetype = "ias";
		}
		JSONObject myResponse = new JSONObject(JSONcontent);
		JSONObject basicInformation = myResponse.getJSONObject("basicInformation");
		JSONObject buyerDetails = myResponse.getJSONObject("buyerDetails");
		JSONObject summary = myResponse.getJSONObject("summary");
		invoice.setAntiFakeCode(basicInformation.getString("antifakeCode"));
		invoice.setDeviceNo(basicInformation.getString("deviceNo"));
		invoice.setInvoiceId(basicInformation.getString("invoiceId"));
		invoice.setInvoiceNo(basicInformation.getString("invoiceNo"));
		invoice.setCurrency(basicInformation.getString("currency"));
		invoice.setInvoiceType(basicInformation.getString("invoiceType"));
		String[] datetimefmtlocaldatetimearr = datetimefmt
				.format(datetimefmtura.parse(basicInformation.getString("issuedDate"))).split(" ");
		String datetimefmtlocaldatetime = datetimefmtlocaldatetimearr[0] + "T" + datetimefmtlocaldatetimearr[1];
		invoice.setDateTimeApproved(
				(basicInformation.getString("issuedDate") != null ? LocalDateTime.parse(datetimefmtlocaldatetime)
						: LocalDateTime.now()));
		invoice.setGrossAmount(summary.getString("grossAmount"));
		invoice.setItemCount(summary.getString("itemCount"));
		invoice.setNetAmount(summary.getString("netAmount"));
		invoice.setQrCode(summary.getString("qrCode"));
		invoice.setTaxAmount(summary.getString("taxAmount"));
		invoice.setCreditNoteJsonRequest(JSONrequest);
		invoice.setCreditNoteJsonResponse(JSONresponse);
		invoice.setApprovalStatus("Approved");
		t110ParsedInvoicesRepo.save(invoice);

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
					SystemPathtoInstallation + "/failedinput/" + resultsfailure.getInternalInvoiceNo() + ".pdf");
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
