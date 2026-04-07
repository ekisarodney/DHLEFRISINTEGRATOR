package com.dhl.service;

import static com.dhl.config.Constants.SystemPathtoInstallation;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import com.dhl.config.MailClient;
import com.dhl.config.SftpConfig.UploadGatewayIas;
import com.dhl.config.SftpConfig.UploadGatewayIbs;
import com.dhl.entity.InvoiceFailures;
import com.dhl.repo.InvoiceFailuresRepo;

@Component
public class FileProcessor {

	@Autowired
	private UploadGatewayIas gatewayIas;

	@Autowired
	private UploadGatewayIbs gatewayIbs;

	private MailClient mailclient;

	@Autowired
	private InvoiceFailuresRepo invoiceFailuresRepo;

	String[] recipients = { "ekisar@gmail.com" };

	private static final String HEADER_FILE_NAME = "file_name";
	SimpleDateFormat formatterwithtime = new SimpleDateFormat("dd/MM/yyyy hh:mm aa");
	SimpleDateFormat datefmt = new SimpleDateFormat("yyyy-MM-dd");

	public void process(Message<Map> msg) {
		String fileName = (String) msg.getHeaders().get(HEADER_FILE_NAME);
		Map content = msg.getPayload();
		String JSONcontent = "";
		String desktopPath = SystemPathtoInstallation + "/output";
		String desktopPathSysErr = SystemPathtoInstallation + "/syserrors";
		desktopPath = desktopPath.replace("\\", "/");
		desktopPathSysErr = desktopPathSysErr.replace("\\", "/");
		String[] Dateadded = datefmt.format(new Date()).split("-");
		if ("00".equals(content.get("returnCode").toString())) {
            JSONcontent = content.get("decodedString").toString();
			String filename = content.get("filename").toString();
			if (content.get("invoicecurrtype").toString().contains("debit")
					|| content.get("invoicecurrtype").toString().contains("regular")
					|| content.get("invoicecurrtype").toString().contains("cash")) {
				try {
					FileWriter fw = new FileWriter(desktopPath + "\\IBS\\" + fileName + "_success.json");
					fw.write(JSONcontent);
					fw.close();
					File myFile = new File(desktopPath + "\\IBS\\" + fileName + "_success.json");
					gatewayIbs.upload(myFile);
					String backupdesktopPath = SystemPathtoInstallation + "/backup/IBS/successes/" + Dateadded[2] + "_"
							+ Dateadded[1] + "_" + Dateadded[0];
					backupdesktopPath = backupdesktopPath.replace("\\", "/");
					File directory = new File(backupdesktopPath);
					if (!directory.exists()) {
						directory.mkdir();
					}
					String src = SystemPathtoInstallation + "/output/IBS/" + fileName + "_success.json";
					String dir = backupdesktopPath;
					Path source = Paths.get(src);
					Path newDir = Paths.get(dir);
					Files.move(source, newDir.resolve(source.getFileName()), StandardCopyOption.REPLACE_EXISTING);
				} catch (Exception e) {
					e.printStackTrace();
					System.out.println(e);
				}
			} else if (content.get("invoicecurrtype").toString().contains("duty")) {
				try {
					FileWriter fw = new FileWriter(desktopPath + "\\IAS\\" + fileName + "_success.json");
					fw.write(JSONcontent);
					fw.close();
					File myFile = new File(desktopPath + "\\IAS\\" + fileName + "_success.json");
					gatewayIas.upload(myFile);
					String backupdesktopPath = SystemPathtoInstallation + "/backup/IAS/successes/" + Dateadded[2] + "_"
							+ Dateadded[1] + "_" + Dateadded[0];
					backupdesktopPath = backupdesktopPath.replace("\\", "/");
					File directory = new File(backupdesktopPath);
					if (!directory.exists()) {
						directory.mkdir();
					}
					String src = SystemPathtoInstallation + "/output/IAS/" + fileName + "_success.json";
					String dir = backupdesktopPath;
					Path source = Paths.get(src);
					Path newDir = Paths.get(dir);
					Files.move(source, newDir.resolve(source.getFileName()), StandardCopyOption.REPLACE_EXISTING);
				} catch (Exception e) {
					e.printStackTrace();
					System.out.println(e);
				}
			}
		} else if ("xx".equals(content.get("returnCode").toString())) {
			if (!content.get("invoicecurrtype").toString().contains("excel_config")) {
				JSONcontent = "{\"decodedString\": \"" + content.get("decodedString").toString() + "\","
						+ "\"returnCode\": \"" + content.get("returnCode").toString() + "\"," + "\"returnMessage\":  \""
						+ content.get("returnMessage").toString() + "\"," + "\"timeStamp\":  \""
						+ formatterwithtime.format(new Date()) + "\"}";
				if (content.get("invoicecurrtype").toString().contains("debit")
						|| content.get("invoicecurrtype").toString().contains("regular")
						|| content.get("invoicecurrtype").toString().contains("cash")) {
					try {
						FileWriter fw = new FileWriter(desktopPath + "\\IBS\\" + fileName + "_error.json");
						fw.write(JSONcontent);
						fw.close();
						File myFile = new File(desktopPath + "\\IBS\\" + fileName + "_error.json");
						gatewayIbs.upload(myFile);

						InvoiceFailures resultsfailure = invoiceFailuresRepo
								.findByInternalInvoiceNoIgnoreCase(content.get("filename").toString().split("\\.")[0]);
						if (resultsfailure != null) {
							resultsfailure.setJsonRequest(
									(content.containsKey("jsonrequest") ? content.get("jsonrequest").toString() : ""));
							resultsfailure.setJsonResponse(
									(content.containsKey("jsonresponse") ? content.get("jsonresponse").toString()
											: ""));
							resultsfailure.setReasonForFailure(content.get("returnMessage").toString());
							resultsfailure.setStatus("pending");
							invoiceFailuresRepo.save(resultsfailure);
						} else {
							InvoiceFailures failure = new InvoiceFailures();
							failure.setDateTimeAdded(LocalDateTime.now());
							failure.setInternalInvoiceNo(content.get("filename").toString().split("\\.")[0]);
							failure.setInternalInvoiceType("ibs");
							failure.setJsonRequest(
									(content.containsKey("jsonrequest") ? content.get("jsonrequest").toString() : ""));
							failure.setJsonResponse(
									(content.containsKey("jsonresponse") ? content.get("jsonresponse").toString()
											: ""));
							failure.setReasonForFailure(content.get("returnMessage").toString());
							failure.setStatus("pending");
							invoiceFailuresRepo.save(failure);
						}
						String backupdesktopPath = SystemPathtoInstallation + "/backup/IBS/failures/" + Dateadded[2]
								+ "_" + Dateadded[1] + "_" + Dateadded[0];
						backupdesktopPath = backupdesktopPath.replace("\\", "/");
						File directory = new File(backupdesktopPath);
						if (!directory.exists()) {
							directory.mkdir();
						}
						String src = SystemPathtoInstallation + "/output/IBS/" + fileName + "_error.json";
						String dir = backupdesktopPath;
						Path source = Paths.get(src);
						Path newDir = Paths.get(dir);
						Files.move(source, newDir.resolve(source.getFileName()), StandardCopyOption.REPLACE_EXISTING);
					} catch (Exception e) {
						e.printStackTrace();
						System.out.println(e);
					}
				} else if (content.get("invoicecurrtype").toString().contains("duty")) {
					try {
						FileWriter fw = new FileWriter(desktopPath + "\\IAS\\" + fileName + "_error.json");
						fw.write(JSONcontent);
						fw.close();
						File myFile = new File(desktopPath + "\\IAS\\" + fileName + "_error.json");
						gatewayIas.upload(myFile);
						InvoiceFailures resultsfailure = invoiceFailuresRepo
								.findByInternalInvoiceNoIgnoreCase(content.get("filename").toString().split("\\.")[0]);
						if (resultsfailure != null) {
							resultsfailure.setJsonRequest(
									(content.containsKey("jsonrequest") ? content.get("jsonrequest").toString() : ""));
							resultsfailure.setJsonResponse(
									(content.containsKey("jsonresponse") ? content.get("jsonresponse").toString()
											: ""));
							resultsfailure.setReasonForFailure(content.get("returnMessage").toString());
							resultsfailure.setStatus("pending");
							invoiceFailuresRepo.save(resultsfailure);
						} else {
							InvoiceFailures failure = new InvoiceFailures();
							failure.setDateTimeAdded(LocalDateTime.now());
							failure.setInternalInvoiceNo(content.get("filename").toString().split("\\.")[0]);
							failure.setInternalInvoiceType("ias");
							failure.setJsonRequest(
									(content.containsKey("jsonrequest") ? content.get("jsonrequest").toString() : ""));
							failure.setJsonResponse(
									(content.containsKey("jsonresponse") ? content.get("jsonresponse").toString()
											: ""));
							failure.setReasonForFailure(content.get("returnMessage").toString());
							failure.setStatus("pending");
							invoiceFailuresRepo.save(failure);
						}
						String backupdesktopPath = SystemPathtoInstallation + "/backup/IAS/failures/" + Dateadded[2]
								+ "_" + Dateadded[1] + "_" + Dateadded[0];
						backupdesktopPath = backupdesktopPath.replace("\\", "/");
						File directory = new File(backupdesktopPath);
						if (!directory.exists()) {
							directory.mkdir();
						}
						String src = SystemPathtoInstallation + "/output/IAS/" + fileName + "_error.json";
						String dir = backupdesktopPath;
						Path source = Paths.get(src);
						Path newDir = Paths.get(dir);
						Files.move(source, newDir.resolve(source.getFileName()), StandardCopyOption.REPLACE_EXISTING);
					} catch (Exception e) {
						e.printStackTrace();
						System.out.println(e);
					}
				} else if (content.containsKey("invoicecurrtype")
						&& (content.get("invoicecurrtype").toString().contains("onetimecredit"))) {
					String customcreditnotedesktopPath = SystemPathtoInstallation + "/customcreditnoteoutput";
					customcreditnotedesktopPath = customcreditnotedesktopPath.replace("\\", "/");
					File directory = new File(customcreditnotedesktopPath);
					if (!directory.exists()) {
						directory.mkdir();
					}
					try {
						FileWriter fw = new FileWriter(customcreditnotedesktopPath + "\\" + fileName + "_error.json");
						fw.write(JSONcontent);
						fw.close();
					} catch (Exception e) {
						e.printStackTrace();
						System.out.println(e);
					}
				} else if (content.containsKey("invoicecurrtype")
						&& (content.get("invoicecurrtype").toString().contains("creditnoteoriginallearn"))) {
					String customcreditnotedesktopPath = SystemPathtoInstallation + "/cnoriginalfileslearnedoutputlog";
					customcreditnotedesktopPath = customcreditnotedesktopPath.replace("\\", "/");
					File directory = new File(customcreditnotedesktopPath);
					if (!directory.exists()) {
						directory.mkdir();
					}
					try {
						FileWriter fw = new FileWriter(customcreditnotedesktopPath + "\\" + fileName + "_error.json");
						fw.write(JSONcontent);
						fw.close();
					} catch (Exception e) {
						e.printStackTrace();
						System.out.println(e);
					}
				}
			}
		} else {
			JSONcontent = "{\"decodedString\": \"" + content.get("decodedString").toString() + "\","
					+ "\"returnCode\": \"" + content.get("returnCode").toString() + "\"," + "\"returnMessage\":  \""
					+ content.get("returnMessage").toString() + "\"," + "\"timeStamp\":  \""
					+ formatterwithtime.format(new Date()) + "\"}";
			if (content.get("invoicecurrtype").toString().contains("debit")
					|| content.get("invoicecurrtype").toString().contains("credit")
					|| content.get("invoicecurrtype").toString().contains("regular")
					|| content.get("invoicecurrtype").toString().contains("cash")) {
				try {
					FileWriter fw = new FileWriter(desktopPath + "\\IBS\\" + fileName + "_error.json");
					fw.write(JSONcontent);
					fw.close();
					File myFile = new File(desktopPath + "\\IBS\\" + fileName + "_error.json");
					gatewayIbs.upload(myFile);

					InvoiceFailures resultsfailure = invoiceFailuresRepo
							.findByInternalInvoiceNoIgnoreCase(content.get("filename").toString().split("\\.")[0]);
					if (resultsfailure != null) {
						resultsfailure.setJsonRequest(
								(content.containsKey("jsonrequest") ? content.get("jsonrequest").toString() : ""));
						resultsfailure.setJsonResponse(
								(content.containsKey("jsonresponse") ? content.get("jsonresponse").toString() : ""));
						resultsfailure.setReasonForFailure(content.get("returnMessage").toString());
						resultsfailure.setStatus("pending");
						invoiceFailuresRepo.save(resultsfailure);
					} else {
						InvoiceFailures failure = new InvoiceFailures();
						failure.setDateTimeAdded(LocalDateTime.now());
						failure.setInternalInvoiceNo(content.get("filename").toString().split("\\.")[0]);
						failure.setInternalInvoiceType("ibs");
						failure.setJsonRequest(
								(content.containsKey("jsonrequest") ? content.get("jsonrequest").toString() : ""));
						failure.setJsonResponse(
								(content.containsKey("jsonresponse") ? content.get("jsonresponse").toString() : ""));
						failure.setReasonForFailure(content.get("returnMessage").toString());
						failure.setStatus("pending");
						invoiceFailuresRepo.save(failure);
					}
					String backupdesktopPath = SystemPathtoInstallation + "/backup/IBS/failures/" + Dateadded[2] + "_"
							+ Dateadded[1] + "_" + Dateadded[0];
					backupdesktopPath = backupdesktopPath.replace("\\", "/");
					File directory = new File(backupdesktopPath);
					if (!directory.exists()) {
						directory.mkdir();
					}
					String src = SystemPathtoInstallation + "/output/IBS/" + fileName + "_error.json";
					String dir = backupdesktopPath;
					Path source = Paths.get(src);
					Path newDir = Paths.get(dir);
					Files.move(source, newDir.resolve(source.getFileName()), StandardCopyOption.REPLACE_EXISTING);
				} catch (Exception e) {
					e.printStackTrace();
					System.out.println(e);
				}
			} else if (content.get("invoicecurrtype").toString().contains("duty")) {
				try {
					FileWriter fw = new FileWriter(desktopPath + "\\IAS\\" + fileName + "_error.json");
					fw.write(JSONcontent);
					fw.close();
					File myFile = new File(desktopPath + "\\IAS\\" + fileName + "_error.json");
					gatewayIas.upload(myFile);

					InvoiceFailures resultsfailure = invoiceFailuresRepo
							.findByInternalInvoiceNoIgnoreCase(content.get("filename").toString().split("\\.")[0]);
					if (resultsfailure != null) {
						resultsfailure.setJsonRequest(
								(content.containsKey("jsonrequest") ? content.get("jsonrequest").toString() : ""));
						resultsfailure.setJsonResponse(
								(content.containsKey("jsonresponse") ? content.get("jsonresponse").toString() : ""));
						resultsfailure.setReasonForFailure(content.get("returnMessage").toString());
						resultsfailure.setStatus("pending");
						invoiceFailuresRepo.save(resultsfailure);
					} else {
						InvoiceFailures failure = new InvoiceFailures();
						failure.setDateTimeAdded(LocalDateTime.now());
						failure.setInternalInvoiceNo(content.get("filename").toString().split("\\.")[0]);
						failure.setInternalInvoiceType("ias");
						failure.setJsonRequest(
								(content.containsKey("jsonrequest") ? content.get("jsonrequest").toString() : ""));
						failure.setJsonResponse(
								(content.containsKey("jsonresponse") ? content.get("jsonresponse").toString() : ""));
						failure.setReasonForFailure(content.get("returnMessage").toString());
						failure.setStatus("pending");
						invoiceFailuresRepo.save(failure);
					}
					String backupdesktopPath = SystemPathtoInstallation + "/backup/IAS/failures/" + Dateadded[2] + "_"
							+ Dateadded[1] + "_" + Dateadded[0];
					backupdesktopPath = backupdesktopPath.replace("\\", "/");
					File directory = new File(backupdesktopPath);
					if (!directory.exists()) {
						directory.mkdir();
					}
					String src = SystemPathtoInstallation + "/output/IAS/" + fileName + "_error.json";
					String dir = backupdesktopPath;
					Path source = Paths.get(src);
					Path newDir = Paths.get(dir);
					Files.move(source, newDir.resolve(source.getFileName()), StandardCopyOption.REPLACE_EXISTING);
				} catch (Exception e) {
					e.printStackTrace();
					System.out.println(e);
				}
			} else if (content.get("invoicecurrtype").toString().contains("onetimecredit")) {
				String customcreditnotedesktopPath = SystemPathtoInstallation + "/customcreditnoteoutput";
				customcreditnotedesktopPath = customcreditnotedesktopPath.replace("\\", "/");
				File directory = new File(customcreditnotedesktopPath);
				if (!directory.exists()) {
					directory.mkdir();
				}
				try {
					FileWriter fw = new FileWriter(customcreditnotedesktopPath + "\\" + fileName + "_error.json");
					fw.write(JSONcontent);
					fw.close();
				} catch (Exception e) {
					e.printStackTrace();
					System.out.println(e);
				}
			}
		}
	}
}
