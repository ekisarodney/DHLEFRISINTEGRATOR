package com.dhl.service;

import static com.dhl.config.Constants.ClientAddress;
import static com.dhl.config.Constants.ClientLegalName;
import static com.dhl.config.Constants.CompanyTinNo;
import static com.dhl.config.Constants.Companyaddress;
import static com.dhl.config.Constants.CompanybusinessName;
import static com.dhl.config.Constants.CompanydeviceNo;
import static com.dhl.config.Constants.CompanyemailAddress;
import static com.dhl.config.Constants.CompanyfileType;
import static com.dhl.config.Constants.CompanygoodsCategoryId;
import static com.dhl.config.Constants.CompanygoodsCategoryName;
import static com.dhl.config.Constants.Companyitem;
import static com.dhl.config.Constants.CompanylegalName;
import static com.dhl.config.Constants.CompanylinePhone;
import static com.dhl.config.Constants.CompanymobilePhone;
import static com.dhl.config.Constants.CompanyplaceOfBusiness;
import static com.dhl.config.Constants.CompanyunitOfMeasure;
import static com.dhl.config.Constants.linenumberidentifierandlinenumberstore;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import org.apache.commons.lang3.ObjectUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.dhl.entity.T109ParsedInvoiceLineDetails;
import com.dhl.entity.T109ParsedInvoices;
import com.dhl.repo.T109ParsedInvoiceLineDetailsRepo;
import com.dhl.repo.T109ParsedInvoicesRepo;
import com.dhl.repo.T110ParsedInvoicesRepo;

public class GetJSONString {
	private final Map<String, Object> invoiceDetail;
	private final String filetype;
	private final String interfaceCode;
	private T110ParsedInvoicesRepo t110ParsedInvoicesRepo;
	private T109ParsedInvoicesRepo t109ParsedInvoicesRepo;
	private T109ParsedInvoiceLineDetailsRepo t109ParsedInvoiceLineDetailsRepo;

	public GetJSONString(Map<String, Object> invoiceDetail, String filetype, String interfaceCode,
			T110ParsedInvoicesRepo t110ParsedInvoicesRepo, T109ParsedInvoicesRepo t109ParsedInvoicesRepo,
			T109ParsedInvoiceLineDetailsRepo t109ParsedInvoiceLineDetailsRepo) {
		this.invoiceDetail = invoiceDetail;
		this.filetype = filetype;
		this.interfaceCode = interfaceCode;
		this.t109ParsedInvoicesRepo = t109ParsedInvoicesRepo;
		this.t109ParsedInvoiceLineDetailsRepo = t109ParsedInvoiceLineDetailsRepo;
		this.t110ParsedInvoicesRepo = t110ParsedInvoicesRepo;
	}

	SimpleDateFormat datefmt = new SimpleDateFormat("dd-MM-yyyy");
	SimpleDateFormat timefmt = new SimpleDateFormat("HH:mm:ss");
	SimpleDateFormat datetimefmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	SimpleDateFormat datefmtinvoice = new SimpleDateFormat("yyyy-MM-dd");
	DecimalFormat dt2 = new DecimalFormat("#.##");

	public String parseinvoicedetails() throws ParseException {
		String content = "{}";
		switch (interfaceCode.toLowerCase()) {
		case "t101": // Get Server Time
			return content;
		case "t103": // Get Server Time
			return content;
		case "t109": // Invoice Upload
			content = gett109JSON(filetype, invoiceDetail);
			ClientLegalName = "";
			ClientAddress = "";
			return content;
		case "t108": // Invoice Details
			content = gett108JSON(filetype, invoiceDetail);
			return content;
		case "t110": // credit note application
			content = gett110JSON(filetype, invoiceDetail);
			return content;
		case "t111": // cancel credit note
			content = gett111JSON(filetype, invoiceDetail);
			return content;
		case "t110custom":
			content = gett110CustomJSON(filetype, invoiceDetail);
			return content;
		case "t119": // query tax payer information by tin
			content = gett119JSON(filetype, invoiceDetail);
			return content;
		case "t144": // query tax payer information by tin
			content = gett144JSON(filetype, invoiceDetail);
			return content;
		case "t121":
			content = gett121JSON();
			return content;
		default:
			return content;
		}
	}

	private String gett108JSON(String filetype, Map<String, Object> invoiceDetail) throws ParseException {
		String content = "";
		if (CompanyfileType.equals(filetype)) {
			String originalinvoicenumber = invoiceDetail.get("originalInvoiceNo").toString();

			content = "{" + "\"invoiceNo\": \"" + originalinvoicenumber + "\"" + "}";
		}
		return content;
	}

	private String gett144JSON(String filetype, Map<String, Object> invoiceDetail) throws ParseException {
		String content = "";
		if (CompanyfileType.equals(filetype)) {
			content = "{" + "\"goodsCode\": \"" + invoiceDetail.get("goodsCode").toString() + "\"" + "}";
		}
		return content;
	}

	private String gett119JSON(String filetype, Map<String, Object> invoiceDetail) throws ParseException {
		String content = "";
		List<Map> rows = (ArrayList) invoiceDetail.get("TableContent");
		if (CompanyfileType.equals(filetype)) {
			String customerTIN = rows.get(0).containsKey("customerTIN") ? rows.get(0).get("customerTIN").toString()
					: rows.get(0).containsKey("tx_pyr_reg_cd") ? rows.get(0).get("tx_pyr_reg_cd").toString() : "";
			content = "{" + "\"tin\": \"" + customerTIN + "\"" + "}";
		}
		return content;
	}

	private String gett111JSON(String filetype, Map<String, Object> invoiceDetail) throws ParseException {
		String content = "";
		if (CompanyfileType.equals(filetype)) {
			String referenceNo = invoiceDetail.get("referenceNo").toString();
			content = "{" + "\"referenceNo\": \"" + referenceNo + "\"," + "\"queryType\": \"1\","
					+ "\"invoiceApplyCategoryCode\": \"101\"" + "}";
		}
		return content;
	}

	private String gett110CustomJSON(String filetype, Map<String, Object> invoiceDetail) throws ParseException {

		String content = "";
		if (CompanyfileType.equals(filetype)) {
			content = invoiceDetail.get("content").toString();
		}

		return content;
	}

	private String gett110JSON(String filetype, Map<String, Object> invoiceDetail) throws ParseException {

		String content = "";
		if (CompanyfileType.equals(filetype)) {
			String issuedDate = "";
			String invoiceTypeString = "";
			String invoiceType = "";
			Boolean maininforeceived = false;
			double totaltax = 0;
			double totalgross = 0;
			double totalnet = 0;
			double nettosubtract = 0;
			double grosstosubtract = 0;
			String reasonfornote = "";
			String taxtype = "";
			double taxRate = 0;
			Map<String, Double> exchangeRates = new HashMap<>();
			Boolean useExchangeRate = false;
			Boolean deemed = false;
			List<Map> rows = (ArrayList) invoiceDetail.get("TableContent");
			taxtype = invoiceDetail.get("taxtype").toString();
			int i = 0;
			String invoicecurrtype = rows.get(0).get("invoicetype").toString().toLowerCase();
			if (!"".equals(invoicecurrtype) && (invoicecurrtype.contains("credit"))) {
				List<String> gdsDetailContents = new ArrayList<>();
				ArrayList<Integer> gdsDetailOrderNumbers = new ArrayList<>();
				double totalnetzerorate = 0;
				double totalnetucclevy = 0;
				double totalnetvat = 0;
				double totalnetexempt = 0;
				double totalnetvatnotapplicable = 0;
				double totalgrosszerorate = 0;
				double totalgrossucclevy = 0;
				double totalgrossvat = 0;
				double totalgrossexempt = 0;
				double totalgrossvatnotapplicable = 0;
				int orderNumber = 0;
				Map<String, String> goodsAndServicesConfigurationOptions;
				// order numbers are pre-assigned per row below via capacity buckets (see assignedOrderNumber)
				String originalinvoicenumber = rows.getFirst().get("orig_dhl_invce_no").toString();
				T109ParsedInvoices originalInvoice = t109ParsedInvoicesRepo.findByInternalInvoiceNoIgnoreCase(originalinvoicenumber);
				JSONArray decodedOriginalGoodsDetailsArray = null;
				if(ObjectUtils.isNotEmpty(originalInvoice) && ObjectUtils.isNotEmpty(originalInvoice.getJsonRequest())) {
					JSONObject jsonRequest = new JSONObject(originalInvoice.getJsonRequest());
					String base64Content = new String(Base64.getDecoder().decode(jsonRequest.getJSONObject("data").getString("content")));
					JSONObject decodedOriginalInvoiceContent = new JSONObject(base64Content);
					decodedOriginalGoodsDetailsArray = decodedOriginalInvoiceContent.getJSONArray("goodsDetails");
				}

				// orderNumber -> tax, taken from the original invoice's sent JSON. The line-details table
				// stores no tax, so this is the only source of per-line tax used to disambiguate same-awb lines.
				// Only the first original invoice's JSON is decoded above.
				Map<Integer, Double> originalTaxByOrder = new HashMap<>();
				if (decodedOriginalGoodsDetailsArray != null) {
					for (int gi = 0; gi < decodedOriginalGoodsDetailsArray.length(); gi++) {
						JSONObject gd = decodedOriginalGoodsDetailsArray.getJSONObject(gi);
						try {
							int on = Integer.parseInt(gd.get("orderNumber").toString().trim());
							double t = Math.abs(Double.parseDouble(gd.get("tax").toString().trim()));
							originalTaxByOrder.put(on, t);
						} catch (Exception ignore) {
						}
					}
				}

				// Build capacity buckets per (originalInvoice|awb). Each bucket is {orderNumber, tax, remainingGross}.
				// orderNumber == line_number in t109_parsed_invoice_line_details; gross_amount is the deductible
				// capacity (gross vs gross); tax comes from the sent JSON and only disambiguates same-awb lines.
				String firstOrig = originalinvoicenumber;
				Map<String, List<double[]>> bucketsByAwb = new HashMap<>();
				Set<String> seenOrigAwb = new HashSet<>();
				for (Map row : rows) {
					String awb = row.get("awb_no").toString();
					String orig = row.get("orig_dhl_invce_no").toString();
					String key = orig + "|" + awb;
					if (!seenOrigAwb.add(key)) {
						continue;
					}
					List<T109ParsedInvoiceLineDetails> lineDetails = t109ParsedInvoiceLineDetailsRepo
							.findByInternalInvoiceNoIgnoreCaseAndLineDescriptionLike(orig, "%" + awb + "%");
					List<double[]> buckets = new ArrayList<>();
					for (T109ParsedInvoiceLineDetails ld : lineDetails) {
						int on;
						double remaining;
						try {
							on = Integer.parseInt(ld.getLineNumber().trim());
							remaining = Math.abs(Double.parseDouble(ld.getGrossAmount()));
						} catch (Exception e) {
							continue;
						}
						double bucketTax = orig.equalsIgnoreCase(firstOrig) ? originalTaxByOrder.getOrDefault(on, -1.0)
								: -1.0;
						buckets.add(new double[] { on, bucketTax, remaining });
					}
					bucketsByAwb.put(key, buckets);
				}

				// Pre-compute each credit row's gross/tax, then assign order numbers largest-deduction-first
				// using greedy best-fit on remaining capacity, so full reversals consume their line before
				// smaller leftovers, which may then deduct against the same order number.
				double[][] rowAmts = new double[rows.size()][];
				for (int ri = 0; ri < rows.size(); ri++) {
					rowAmts[ri] = computeAmounts(rows.get(ri), taxtype);
				}
				Integer[] rowOrder = new Integer[rows.size()];
				for (int ri = 0; ri < rows.size(); ri++) {
					rowOrder[ri] = ri;
				}
				Arrays.sort(rowOrder, (a, b) -> Double.compare(rowAmts[b][0], rowAmts[a][0]));
				Integer[] assignedOrderNumber = new Integer[rows.size()];
				for (int idx = 0; idx < rowOrder.length; idx++) {
					int ri = rowOrder[idx];
					Map row = rows.get(ri);
					String key = row.get("orig_dhl_invce_no").toString() + "|" + row.get("awb_no").toString();
					assignedOrderNumber[ri] = pickBucket(bucketsByAwb.get(key), rowAmts[ri][0], rowAmts[ri][2]);
				}

				for (Map row : rows) {
					goodsAndServicesConfigurationOptions = new HashMap<>();
					String individualTaxType = row.get("individualTaxType").toString();
					String itemDescription = Companyitem;
					String item = (deemed == true ? itemDescription.trim() + " (Deemed)" : itemDescription);
					String currency = row.get("bll_crncy_cd").toString();
					String awb_no = row.get("awb_no").toString();
					String itemCode = (("ugx".equals(currency.toLowerCase())) ? "103" : "104");
					originalinvoicenumber = row.get("orig_dhl_invce_no").toString();
					if (originalinvoicenumber.toLowerCase().trim().startsWith("d")) {
						item = "Reimbursement";
						if (!"UGX".equals(currency)) {
							currency = "UGX";
							itemCode = (("ugx".equals(currency.toLowerCase())) ? "107" : "108");
							if (!useExchangeRate) {
								InterfaceCodeResponses interfacecode = new InterfaceCodeResponses("T121", invoiceDetail,
										t110ParsedInvoicesRepo, t109ParsedInvoicesRepo,
										t109ParsedInvoiceLineDetailsRepo);
								Map decodedcontent = interfacecode.returnresponceforinterfacecode();
								if ("00".equals(decodedcontent.get("returnCode").toString())) {
									String JSONcontent = decodedcontent.get("decodedString").toString();
									JSONObject myResponse = new JSONObject(JSONcontent);
									if (!"".equals(myResponse.getString("rate"))) {
										exchangeRates.put(myResponse.getString("currency").toLowerCase().trim(),
												Double.parseDouble(myResponse.getString("rate").trim()));
									}
									useExchangeRate = true;
								}
							}
						} else {
							itemCode = (("ugx".equals(currency.toLowerCase())) ? "107" : "108");
						}
					}
					String qty = "-1";
					String unitOfMeasure = CompanyunitOfMeasure;
					Map<String, Object> Jsoncontent = new HashMap<>();
					Jsoncontent.put("goodsCode", itemCode);
					InterfaceCodeResponses interfacecode1 = new InterfaceCodeResponses("T144", Jsoncontent,
							t110ParsedInvoicesRepo, t109ParsedInvoicesRepo, t109ParsedInvoiceLineDetailsRepo);
					Map returneddecodedcontent = interfacecode1.returnresponceforinterfacecode();
					if ("00".equals(returneddecodedcontent.get("returnCode").toString())) {
						String JSONcontent = returneddecodedcontent.get("decodedString").toString();
						JSONArray myResponse = new JSONArray(JSONcontent);
						if (myResponse.length() > 0) {
							JSONObject service = myResponse.getJSONObject(0);
							unitOfMeasure = service.getString("measureUnit");
						}
					}
					String invoicenumber = row.get("dhl_invce_no").toString();
					String goodsCategoryId = CompanygoodsCategoryId;
					String goodsCategoryName = CompanygoodsCategoryName;
					double tax = 0;
					if ("".equals(reasonfornote)) {
						reasonfornote = row.get("reasonfornote").toString();
					}

					String originalInvoiceId = "0000";
					String originalInvoiceNo = "0000";
					String grossoninvoice = row.get("total_net").toString().replaceAll(",", "");
					String netoninvoice = row.get("gross").toString().replaceAll(",", "");
					String taxoninvoice = row.get("total_tax").toString().replaceAll(",", "");
					String discountoninvoice = row.get("discount").toString().replaceAll(",", "");
					double net = 0;
					double gross = 0;
					if ("".equals(grossoninvoice)) {
						if (!"".equals(netoninvoice)) {

							gross = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))))
									+ Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(taxoninvoice)))));
						}
					} else {
						gross = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))));
					}
					if ("".equals(netoninvoice)) {
						if (!"".equals(grossoninvoice)) {
							net = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))))
									- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(taxoninvoice)))));
						}
					} else {
						net = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))));
					}
					if ("".equals(taxoninvoice)) {
						if (!"".equals(grossoninvoice) && !"".equals(netoninvoice)) {
							tax = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))))
									- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))));
						}
					} else {
						tax = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(taxoninvoice)))));
					}
					if (!"".equals(discountoninvoice)) {
						net = Double.parseDouble(dt2.format(net
								- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(discountoninvoice)))))));
					}
					if ("vat".equals(taxtype.toLowerCase())) {
						taxRate = 0.18;
						tax = Double.parseDouble(dt2.format(gross - net));
					} else if ("ucclevy".equals(taxtype.toLowerCase())) {
						taxRate = 0;
						tax = Double.parseDouble(dt2.format(net * taxRate));
						gross = Double.parseDouble(dt2.format(net + tax));
						tax = Double.parseDouble(dt2.format(gross - net));
					} else if ("ucc+vat".equals(taxtype.toLowerCase())) {
						taxRate = 0.18;
						tax = Double.parseDouble(dt2.format(net * taxRate));
						gross = Double.parseDouble(dt2.format(net + tax));
						tax = Double.parseDouble(dt2.format(gross - net));
					} else if ("ucc+vat+vatzero".equals(taxtype.toLowerCase()) && "ucc+vat".equals(individualTaxType)) {
						taxRate = 0.18;
						tax = Double.parseDouble(dt2.format(net * taxRate));
						gross = Double.parseDouble(dt2.format(net + tax));
						tax = Double.parseDouble(dt2.format(gross - net));
					} else if ("ucclevy+vatzero".equals(taxtype.toLowerCase())) {
						taxRate = 0;
					} else if ("vatzero".equals(taxtype.toLowerCase())) {
						taxRate = 0;
					} else if ("vatzero+vat".equals(taxtype.toLowerCase())) {
						taxRate = 0.18;
					} else if ("vatzero+exempt".equals(taxtype.toLowerCase())) {
						taxRate = 0;
					} else if ("exempt".equals(taxtype.toLowerCase())) {
						taxRate = 0;
					} else if ("vatnotapplicable".equals(taxtype.toLowerCase())) {
						taxRate = 0;
					} else if ("vat+exempt".equals(taxtype.toLowerCase())) {
						taxRate = 0.18;
					} else if ("vat+exempt+vatzero".equals(taxtype.toLowerCase())) {
						taxRate = 0.18;
					} else {
						taxRate = 0.18;
					}
					double unitPrice = gross;
					double total = unitPrice;
					String deemedFlag = (deemed == false ? "2" : "1");
					String exciseFlag = "2";

					try {
						T109ParsedInvoices results = t109ParsedInvoicesRepo
								.findByInternalInvoiceNoIgnoreCase(originalinvoicenumber);
						if (results != null) {
							originalInvoiceId = results.getInvoiceId();
							originalInvoiceNo = results.getInvoiceNo();
						}
						// orderNumber was pre-assigned (largest-deduction-first, capacity best-fit) before this loop.
						// Fall back to the row index when no original line could be matched.
						orderNumber = (assignedOrderNumber[i] != null) ? assignedOrderNumber[i] : i;
					} catch (Exception e) {
						e.printStackTrace();
						System.out.println(e.toString());
					}

					if (maininforeceived == false) {
						issuedDate = datetimefmt.format(new Date());

						invoiceTypeString = row.get("invoicetype").toString().toLowerCase();
						invoiceType = "1";
						if (!"".equals(invoiceTypeString) && invoiceTypeString.contains("debit")) {
							invoiceType = "4";
						} else if (!"".equals(invoiceTypeString) && invoiceTypeString.contains("regular")) {
							invoiceType = "1";
						}
						content = "{\"oriInvoiceId\": \"" + originalInvoiceId + "\"," + "\"oriInvoiceNo\": \""
								+ originalInvoiceNo + "\"," + "\"reasonCode\": \"105\"," + "\"reason\": \""
								+ reasonfornote + "\"," + "\"applicationTime\": \"" + issuedDate + "\","
								+ "\"invoiceApplyCategoryCode\": \"101\"," + "\"currency\": \"" + currency + "\","
								+ "\"source\": \"106\"," + "\"sellersReferenceNo\":\"" + invoicenumber + "\","
								+ "\"goodsDetails\": [";
						maininforeceived = true;
					}
					// if (i > 0) {
					// content = content + ",";
					// }
					String unsortedGoodsDetailContent = "{" + "\"item\": \""
							+ (deemed == true ? item + " (Deemed)" : item) + "\"," + "\"itemCode\": \"" + itemCode
							+ "\"," + "\"qty\": \"" + qty + "\"," + "\"unitOfMeasure\": \"" + unitOfMeasure + "\","
							+ "\"unitPrice\": \"" + dt2.format(unitPrice) + "\"," + "\"total\": \"-" + dt2.format(total)
							+ "\"," + "\"taxRate\": \""
							+ (!"exempt".equals(individualTaxType)
									? (!"vatzero".equals(individualTaxType) ? (taxRate <= 0 ? "0" : taxRate) : "0")
									: "-")
							+ "\"," + "\"tax\": \"" + ("ucclevy+vatzero".equals(taxtype.toLowerCase()) ? "0"
							: (tax <= 0 ? "0" : "-" +dt2.format(tax)))
							+ "\",";

					unsortedGoodsDetailContent = unsortedGoodsDetailContent + "\"orderNumber\": \"" + orderNumber
							+ "\"," + "\"deemedFlag\": \"" + deemedFlag + "\"," + "\"exciseFlag\": \"" + exciseFlag
							+ "\"," + "\"goodsCategoryId\": \"" + goodsCategoryId + "\"," + "\"goodsCategoryName\": \""
							+ goodsCategoryName + "\"" + "}";

					gdsDetailOrderNumbers.add(orderNumber);
					gdsDetailContents.add(unsortedGoodsDetailContent);
					totaltax = Double.parseDouble(dt2.format(totaltax + tax));
					totalgross = Double.parseDouble(dt2.format(totalgross + gross));
					totalnet = Double.parseDouble(dt2.format(totalnet + net));
					if ("ucclevy+vatzero".equals(taxtype.toLowerCase()) && tax == 0) {
						nettosubtract = Double.parseDouble(dt2.format(nettosubtract + net));
						grosstosubtract = Double.parseDouble(dt2.format(grosstosubtract + gross));
					}
					switch (individualTaxType) {
					case "vat":
						totalnetvat = Double.parseDouble(dt2.format(totalnetvat + net));
						break;
					case "exempt":
						totalnetexempt = Double.parseDouble(dt2.format(totalnetexempt + net));
						break;
					case "vatzero":
						totalnetzerorate = Double.parseDouble(dt2.format(totalnetzerorate + net));
						break;
					case "ucclevy":
						totalnetucclevy = Double.parseDouble(dt2.format(totalnetucclevy + net));
						break;
					case "vatnotapplicable":
						totalnetvatnotapplicable = Double.parseDouble(dt2.format(totalnetvatnotapplicable + net));
						break;
					case "ucc+vat":
						totalnetvat = Double.parseDouble(dt2.format(totalnetvat + net));
						totalgrossvat = Double.parseDouble(dt2.format(totalgrossvat + (net * 1.18)));
						totalnetucclevy = Double.parseDouble(dt2.format(totalnetucclevy + 0));
						totalgrossucclevy = Double.parseDouble(dt2.format(totalgrossucclevy + (net * 0.02)));
						break;
					case "ucclevy+vatzero":
						totalnetzerorate = Double.parseDouble(dt2.format(totalnetzerorate + net));
						totalgrosszerorate = Double.parseDouble(dt2.format(totalgrosszerorate + gross));
						totalnetucclevy = Double.parseDouble(dt2.format(totalnetucclevy + 0));
						totalgrossucclevy = Double.parseDouble(dt2.format(totalgrossucclevy + (net * 0.02)));
						break;

					}
					i++;
					// orderNumber is pre-assigned per row above (no sequential increment)
				}
				// Emit goods details sorted by order number; duplicates (leftover deductions sharing an
				// order number) are preserved because the collector is a list, not a map keyed by order number.
				Integer[] emitOrder = new Integer[gdsDetailOrderNumbers.size()];
				for (int eo = 0; eo < emitOrder.length; eo++) {
					emitOrder[eo] = eo;
				}
				Arrays.sort(emitOrder,
						(x, y) -> Integer.compare(gdsDetailOrderNumbers.get(x), gdsDetailOrderNumbers.get(y)));
				int counter = 0;
				for (int eo = 0; eo < emitOrder.length; eo++) {
					content = content + gdsDetailContents.get(emitOrder[eo]);
					if (counter != emitOrder.length - 1) {
						content = content + ",";
					}
					counter++;
				}
				content = content + "],\"taxDetails\": [";

				if ("vat".equals(taxtype.toLowerCase())) {
					if (deemed) {
						content = content + "{" + "\"taxCategory\": \"Deemed\"," + "\"taxCategoryCode\":\"04\",";
					} else {
						content = content + "{" + "\"taxCategory\": \"Standard\"," + "\"taxCategoryCode\":\"01\",";
					}
					content = content + "\"netAmount\": \"-" + dt2.format(totalnet) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"-" + dt2.format(totaltax)
							+ "\"," + "\"grossAmount\": \"-" + dt2.format(totalgross) + "\","
							+ "\"taxRateName\": \"VAT\"" + "}]," + "\"summary\":{" + "\"netAmount\": \"-"
							+ dt2.format(totalnet) + "\"," + "\"taxAmount\": \"-" + dt2.format((totalnet * taxRate))
							+ "\"," + "\"grossAmount\": \"-"
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * taxRate))))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \"-"
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * taxRate))))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("vatnotapplicable".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"VAT Not Applicable\"," + "\"taxCategoryCode\":\"11\","
							+ "\"netAmount\": \"" + dt2.format(totalnet) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \""
							+ dt2.format(totalnet) + "\"," + "\"taxRateName\": \"VAT Not Applicable\"" + "}],"
							+ "\"summary\":{" + "\"netAmount\": \"" + dt2.format(totalnet) + "\"," + "\"taxAmount\": \""
							+ dt2.format((totalnet * 0)) + "\"," + "\"grossAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("ucclevy+vatzero".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\","
							+ "\"netAmount\": \"-" + dt2.format(totalnetzerorate+totalnetucclevy) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \"-"
							+ dt2.format(totalnetzerorate+totalnetucclevy) + "\"," + "\"taxRateName\": \"zero-rated\"" + "},{"
							+ "\"taxCategory\": \"UCC Levy\"," + "\"taxCategoryCode\":\"09\"," + "\"netAmount\": \"-"
							+ dt2.format(((totalnetucclevy) * 0.02)) + "\"," + "\"taxRate\": \"0\","
							+ "\"taxAmount\": \"0\","
							+ "\"grossAmount\": \"-" + dt2.format(((totalnetucclevy) * 0.02)) + "\","
							+ "\"taxRateName\": \"UCC LEVY\"" + "}]," + "\"summary\":{" + "\"netAmount\": \"-"
							+ dt2.format((totalgrosszerorate + totalgrossucclevy)) + "\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \"-"
							+ dt2.format((totalgrosszerorate + totalgrossucclevy))
							+ "\"," + "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\""
							+ "},\"payWay\": [{" + "\"paymentMode\": \"107\"," + "\"paymentAmount\": \"-"
							+ dt2.format((totalgrosszerorate + totalgrossucclevy))
							+ "\"," + "\"orderNumber\": \"6\"" + "}]";
				} else if ("ucc+vat+vatzero".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Standard\"," + "\"taxCategoryCode\":\"01\","
							+ "\"netAmount\": \"-" + dt2.format(totalnetvat) + "\"," + "\"taxRate\": \"0.18\","
							+ "\"taxAmount\": \"-" + dt2.format((totalgrossvat - totalnetvat)) + "\","
							+ "\"grossAmount\": \"-" + dt2.format(totalgrossvat) + "\"," + "\"taxRateName\": \"VAT\""
							+ "},{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\"," + "\"netAmount\": \"-"
							+ dt2.format(totalnetzerorate+totalnetucclevy) + "\"," + "\"taxRate\": \"0\"," + "\"taxAmount\": \"0\","
							+ "\"grossAmount\": \"-" + dt2.format(totalgrosszerorate+totalnetucclevy) + "\","
							+ "\"taxRateName\": \"zero-rated\"" + "},{" + "\"taxCategory\": \"UCC Levy\","
							+ "\"taxCategoryCode\":\"09\"," + "\"netAmount\": \"-"
							+ dt2.format((totalgrossucclevy - totalnetucclevy)) + "\","
							+ "\"taxAmount\": \"0\","+ "\"taxRate\": \"0\"," + "\"grossAmount\": \"-"
							+ dt2.format((totalgrossucclevy - totalnetucclevy)) + "\"," + "\"taxRateName\": \"UCC LEVY\"" + "}],"
							+ "\"summary\":{" + "\"netAmount\": \"-"
							+ dt2.format((totalnetzerorate + totalnetvat + totalgrossucclevy)) + "\","
							+ "\"taxAmount\": \"-"
							+ dt2.format((totalgrossvat - totalnetvat))+ "\"," + "\"grossAmount\": \"-"
							+ dt2.format((totalgrosszerorate + totalgrossvat + totalgrossucclevy)) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \"-"
							+ dt2.format((totalgrosszerorate + totalgrossvat + totalgrossucclevy)) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("ucclevy".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \""
							+ ((taxRate == 0.0 || taxRate == 0) ? "Zero" : "Standard") + "\","
							+ "\"taxCategoryCode\": \"" + ((taxRate == 0.0 || taxRate == 0) ? "02" : "01") + "\","
							+ "\"netAmount\": \"-" + dt2.format(totalnet) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"-" + dt2.format(totaltax)
							+ "\"," + "\"grossAmount\": \"-" + dt2.format(totalgross) + "\"," + "\"taxRateName\": \""
							+ ((taxRate == 0.0 || taxRate == 0) ? "zero-rated" : "VAT") + "\"" + "},{"
							+ "\"taxCategory\": \"UCC Levy\"," + "\"taxCategoryCode\":\"09\"," + "\"netAmount\": \"-"
							+ dt2.format((totalnet * 0.02)) + "\"," + "\"taxAmount\": \"0\"," + "\"taxRate\": \"0\","
							+ "\"grossAmount\": \"-"
							+ dt2.format((totalnet * 0.02)) + "\"," + "\"taxRateName\": \"UCC LEVY\"" + "}],"
							+ "\"summary\":{" + "\"netAmount\": \"-" + dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0.02))))) + "\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"-"
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0.02))))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \"-"
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0.02))))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("ucc+vat".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Standard\"," + "\"taxCategoryCode\":\"01\","
							+ "\"netAmount\": \"-" + dt2.format(totalnet) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"-" + dt2.format(totaltax)
							+ "\"," + "\"grossAmount\": \"-" + dt2.format(totalgross) + "\","
							+ "\"taxRateName\": \"VAT\"" + "},{" + "\"taxCategory\": \"UCC Levy\","
							+ "\"taxCategoryCode\":\"09\"," + "\"netAmount\": \"-"
							+ dt2.format((totalnet * 0.02)) + "\"," + "\"taxAmount\": \"0\","+ "\"taxRate\": \"0\","
							+ "\"grossAmount\": \"-"
							+ dt2.format((totalnet * 0.02)) + "\"," + "\"taxRateName\": \"UCC LEVY\"" + "}],";
					content = content + "\"summary\":{" + "\"netAmount\": \"-" + dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0.02))))) + "\","
							+ "\"taxAmount\": \"-"
							+ dt2.format(totaltax) + "\","
							+ "\"grossAmount\": \"-"
							+ dt2.format(totalgross + Double.parseDouble(dt2.format(totalnet * 0.02))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \"-"
							+ dt2.format(totalgross + Double.parseDouble(dt2.format(totalnet * 0.02))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("vatzero".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\","
							+ "\"netAmount\": \"-" + dt2.format(totalnet) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \"-"
							+ dt2.format(totalnet) + "\"," + "\"taxRateName\": \"zero-rated\"" + "}]," + "\"summary\":{"
							+ "\"netAmount\": \"-" + dt2.format(totalnet) + "\"," + "\"taxAmount\": \""
							+ dt2.format((totalnet * 0)) + "\"," + "\"grossAmount\": \"-"
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \"-"
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("vatzero+vat".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\","
							+ "\"netAmount\": \"-" + dt2.format(totalnetzerorate) + "\"," + "\"taxRate\": \"0\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"-" + dt2.format(totalnetzerorate) + "\","
							+ "\"taxRateName\": \"zero-rated\"" + "},{" + "\"taxCategory\": \"Standard\","
							+ "\"taxCategoryCode\":\"01\"," + "\"netAmount\": \"-" + dt2.format(totalnetvat) + "\","
							+ "\"taxRate\": \"0.18\"," + "\"taxAmount\": \"-" + dt2.format((totalnetvat * 0.18)) + "\","
							+ "\"grossAmount\": \"-"
							+ dt2.format((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18))))) + "\","
							+ "\"taxRateName\": \"VAT\"" + "}]," + "\"summary\":{" + "\"netAmount\": \"-"
							+ dt2.format((totalnetzerorate + totalnetvat)) + "\"," + "\"taxAmount\": \"-"
							+ dt2.format((totalnetvat * 0.18)) + "\"," + "\"grossAmount\": \"-"
							+ dt2.format((totalnetzerorate + Double.parseDouble(dt2
									.format(((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18)))))))))
							+ "\"," + "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\""
							+ "},\"payWay\": [{" + "\"paymentMode\": \"107\"," + "\"paymentAmount\": \"-"
							+ dt2.format((totalnetzerorate + Double.parseDouble(dt2
									.format(((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18)))))))))
							+ "\"," + "\"orderNumber\": \"6\"" + "}]";
				} else if ("exempt".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Exempt\"," + "\"taxCategoryCode\":\"03\","
							+ "\"netAmount\": \"-" + dt2.format(totalnet) + "\"," + "\"taxRate\": \"-\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"-" + dt2.format(totalnet) + "\","
							+ "\"taxRateName\": \"Exempt\"" + "}]," + "\"summary\":{" + "\"netAmount\": \"-"
							+ dt2.format(totalnet) + "\"," + "\"taxAmount\": \"" + dt2.format((totalnet * 0)) + "\","
							+ "\"grossAmount\": \"-"
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \"-"
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("vat+exempt".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Exempt\"," + "\"taxCategoryCode\":\"03\","
							+ "\"netAmount\": \"-" + dt2.format(totalnetexempt) + "\"," + "\"taxRate\": \"-\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"-" + dt2.format(totalnetexempt) + "\","
							+ "\"taxRateName\": \"Exempt\"" + "},{" + "\"taxCategory\": \"Standard\","
							+ "\"taxCategoryCode\":\"01\"," + "\"netAmount\": \"-" + dt2.format(totalnetvat) + "\","
							+ "\"taxRate\": \"0.18\"," + "\"taxAmount\": \"-" + dt2.format((totalnetvat * 0.18)) + "\","
							+ "\"grossAmount\": \"-"
							+ dt2.format((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18))))) + "\","
							+ "\"taxRateName\": \"VAT\"" + "}]," + "\"summary\":{" + "\"netAmount\": \"-"
							+ dt2.format((totalnetexempt + totalnetvat)) + "\"," + "\"taxAmount\": \"-"
							+ dt2.format((totalnetvat * 0.18)) + "\"," + "\"grossAmount\": \"-"
							+ dt2.format((totalnetexempt + Double.parseDouble(dt2
									.format(((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18)))))))))
							+ "\"," + "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\""
							+ "},\"payWay\": [{" + "\"paymentMode\": \"107\"," + "\"paymentAmount\": \"-"
							+ dt2.format((totalnetexempt + Double.parseDouble(dt2
									.format(((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18)))))))))
							+ "\"," + "\"orderNumber\": \"6\"" + "}]";
				} else if ("vat+exempt+vatzero".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\","
							+ "\"netAmount\": \"-" + dt2.format(totalnetzerorate) + "\"," + "\"taxRate\": \"0\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"-" + dt2.format(totalnetzerorate) + "\","
							+ "\"taxRateName\": \"zero-rated\"" + "},{" + "\"taxCategory\": \"Standard\","
							+ "\"taxCategoryCode\":\"01\"," + "\"netAmount\": \"-" + dt2.format(totalnetvat) + "\","
							+ "\"taxRate\": \"0.18\"," + "\"taxAmount\": \"-" + dt2.format((totalnetvat * 0.18)) + "\","
							+ "\"grossAmount\": \"-"
							+ dt2.format((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18))))) + "\","
							+ "\"taxRateName\": \"VAT\"" + "},{" + "\"taxCategory\": \"Exempt\","
							+ "\"taxCategoryCode\":\"03\"," + "\"netAmount\": \"-" + dt2.format(totalnetexempt) + "\","
							+ "\"taxRate\": \"-\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \"-"
							+ dt2.format(totalnetexempt) + "\"," + "\"taxRateName\": \"Exempt\"" + "}],"
							+ "\"summary\":{" + "\"netAmount\": \"-"
							+ dt2.format((totalnetzerorate + totalnetvat + totalnetexempt)) + "\","
							+ "\"taxAmount\": \"-" + dt2.format((totalnetvat * 0.18)) + "\"," + "\"grossAmount\": \"-"
							+ dt2.format((totalnetzerorate + totalnetexempt
									+ Double.parseDouble(dt2.format(
											((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18)))))))))
							+ "\"," + "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\""
							+ "},\"payWay\": [{" + "\"paymentMode\": \"107\"," + "\"paymentAmount\": \"-"
							+ dt2.format((totalnetzerorate + totalnetexempt
									+ Double.parseDouble(dt2.format(
											((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18)))))))))
							+ "\"," + "\"orderNumber\": \"6\"" + "}]";
				} else if ("vatzero+exempt".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\","
							+ "\"netAmount\": \"-" + dt2.format(totalnetzerorate) + "\"," + "\"taxRate\": \"0\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"-" + dt2.format(totalnetzerorate) + "\","
							+ "\"taxRateName\": \"zero-rated\"" + "},{" + "\"taxCategory\": \"Exempt\","
							+ "\"taxCategoryCode\":\"03\"," + "\"netAmount\": \"-" + dt2.format(totalnetexempt) + "\","
							+ "\"taxRate\": \"-\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \"-"
							+ dt2.format(totalnetexempt) + "\"," + "\"taxRateName\": \"Exempt\"" + "}],"
							+ "\"summary\":{" + "\"netAmount\": \"-" + dt2.format((totalnetzerorate + totalnetexempt))
							+ "\"," + "\"taxAmount\": \"" + dt2.format(((totalnetzerorate + totalnetexempt) * 0))
							+ "\"," + "\"grossAmount\": \"-" + dt2.format((totalnetzerorate + totalnetexempt)) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \"-"
							+ dt2.format((totalnetzerorate + totalnetexempt)) + "\"," + "\"orderNumber\": \"6\"" + "}]";
				}
				if (invoicecurrtype.contains("credit")) {
					content = content + ",\"extend\": {" + "\"reason\": \"" + reasonfornote + "\","
							+ "\"reasonCode\": \"102\"" + "}}";

				} else {
					content = content + "}";
				}
			}
		}
		return content;
	}

	// Computes {gross, net, tax, taxRate} for a credit-note row using the same rules as the main loop.
	// Used by the pre-assignment pass so its amounts match exactly what the goods detail later reports.
	private double[] computeAmounts(Map row, String taxtype) {
		String individualTaxType = row.get("individualTaxType").toString();
		String grossoninvoice = row.get("total_net").toString().replaceAll(",", "");
		String netoninvoice = row.get("gross").toString().replaceAll(",", "");
		String taxoninvoice = row.get("total_tax").toString().replaceAll(",", "");
		String discountoninvoice = row.get("discount").toString().replaceAll(",", "");
		double net = 0;
		double gross = 0;
		double tax = 0;
		double taxRate = 0;
		if ("".equals(grossoninvoice)) {
			if (!"".equals(netoninvoice)) {
				gross = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))))
						+ Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(taxoninvoice)))));
			}
		} else {
			gross = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))));
		}
		if ("".equals(netoninvoice)) {
			if (!"".equals(grossoninvoice)) {
				net = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))))
						- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(taxoninvoice)))));
			}
		} else {
			net = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))));
		}
		if ("".equals(taxoninvoice)) {
			if (!"".equals(grossoninvoice) && !"".equals(netoninvoice)) {
				tax = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))))
						- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))));
			}
		} else {
			tax = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(taxoninvoice)))));
		}
		if (!"".equals(discountoninvoice)) {
			net = Double.parseDouble(dt2.format(net
					- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(discountoninvoice)))))));
		}
		if ("vat".equals(taxtype.toLowerCase())) {
			taxRate = 0.18;
			tax = Double.parseDouble(dt2.format(gross - net));
		} else if ("ucclevy".equals(taxtype.toLowerCase())) {
			taxRate = 0;
			tax = Double.parseDouble(dt2.format(net * taxRate));
			gross = Double.parseDouble(dt2.format(net + tax));
			tax = Double.parseDouble(dt2.format(gross - net));
		} else if ("ucc+vat".equals(taxtype.toLowerCase())) {
			taxRate = 0.18;
			tax = Double.parseDouble(dt2.format(net * taxRate));
			gross = Double.parseDouble(dt2.format(net + tax));
			tax = Double.parseDouble(dt2.format(gross - net));
		} else if ("ucc+vat+vatzero".equals(taxtype.toLowerCase()) && "ucc+vat".equals(individualTaxType)) {
			taxRate = 0.18;
			tax = Double.parseDouble(dt2.format(net * taxRate));
			gross = Double.parseDouble(dt2.format(net + tax));
			tax = Double.parseDouble(dt2.format(gross - net));
		} else if ("ucclevy+vatzero".equals(taxtype.toLowerCase())) {
			taxRate = 0;
		} else if ("vatzero".equals(taxtype.toLowerCase())) {
			taxRate = 0;
		} else if ("vatzero+vat".equals(taxtype.toLowerCase())) {
			taxRate = 0.18;
		} else if ("vatzero+exempt".equals(taxtype.toLowerCase())) {
			taxRate = 0;
		} else if ("exempt".equals(taxtype.toLowerCase())) {
			taxRate = 0;
		} else if ("vatnotapplicable".equals(taxtype.toLowerCase())) {
			taxRate = 0;
		} else if ("vat+exempt".equals(taxtype.toLowerCase())) {
			taxRate = 0.18;
		} else if ("vat+exempt+vatzero".equals(taxtype.toLowerCase())) {
			taxRate = 0.18;
		} else {
			taxRate = 0.18;
		}
		return new double[] { gross, net, tax, taxRate };
	}

	// Picks the original line (bucket) a credit deduction maps to and consumes that much capacity.
	// Tiered match: (1) tax matches and capacity is enough -> best-fit (smallest sufficient remaining);
	// (2) capacity is enough, ignoring tax -> best-fit; (3) no bucket has enough capacity -> largest
	// remaining, preferring a tax match. Returns the order number, or null when no bucket exists.
	private Integer pickBucket(List<double[]> buckets, double gross, double tax) {
		if (buckets == null || buckets.isEmpty()) {
			return null;
		}
		double eps = 0.01;
		double[] best = null;
		// Tier 1: tax match + sufficient capacity, best-fit.
		for (double[] b : buckets) {
			if (b[1] >= 0 && Math.abs(b[1] - tax) < eps && b[2] >= gross - eps) {
				if (best == null || b[2] < best[2]) {
					best = b;
				}
			}
		}
		// Tier 2: sufficient capacity ignoring tax, best-fit.
		if (best == null) {
			for (double[] b : buckets) {
				if (b[2] >= gross - eps) {
					if (best == null || b[2] < best[2]) {
						best = b;
					}
				}
			}
		}
		// Tier 3a: no sufficient capacity, prefer a tax match with the largest remaining.
		if (best == null) {
			for (double[] b : buckets) {
				if (b[1] >= 0 && Math.abs(b[1] - tax) < eps && (best == null || b[2] > best[2])) {
					best = b;
				}
			}
		}
		// Tier 3b: still nothing, take the largest remaining bucket.
		if (best == null) {
			for (double[] b : buckets) {
				if (best == null || b[2] > best[2]) {
					best = b;
				}
			}
		}
		if (best == null) {
			return null;
		}
		best[2] = best[2] - gross;
		return (int) Math.round(best[0]);
	}

	private String gett109JSON(String filetype, Map<String, Object> invoiceDetail) throws ParseException {

		String content = "";
		if (CompanyfileType.equals(filetype)) {
			String issuedDate = "";
			String invoiceTypeString = "";
			String invoiceType = "";
			Boolean maininforeceived = false;
			double totaltax = 0;
			double totalgross = 0;
			double totalnet = 0;
			double nettosubtract = 0;
			double grosstosubtract = 0;
			String reasonfornote = "";
			String taxtype = "";
			double taxRate = 0;
			Boolean deemed = false;
			List<Map> rows = (ArrayList) invoiceDetail.get("TableContent");
			taxtype = invoiceDetail.get("taxtype").toString();
			deemed = invoiceDetail.containsKey("deemed") && !"".equals(invoiceDetail.get("deemed").toString());
			String paymentMode = "107";
			String orderNumber = "6";
			int i = 0;
			String invoicecurrtype = rows.get(0).get("invoicetype").toString().toLowerCase();
			if (!"".equals(invoicecurrtype) && (invoicecurrtype.contains("debit") || invoicecurrtype.contains("regular")
					|| invoicecurrtype.contains("cash"))) {
				linenumberidentifierandlinenumberstore = new ArrayList<>();
				double totalnetzerorate = 0;
				double totalnetucclevy = 0;
				double totalnetvat = 0;
				double totalnetexempt = 0;
				double totalnetvatnotapplicable = 0;
				double totalgrosszerorate = 0;
				double totalgrossucclevy = 0;
				double totalgrossvat = 0;
				double totalgrossexempt = 0;
				double totalgrossvatnotapplicable = 0;
				Map<String, String> goodsAndServicesConfigurationOptions;
				for (Map row : rows) {
					HashMap<String, String> lineDescriptionAndLineNumbers = new HashMap<>();
					goodsAndServicesConfigurationOptions = new HashMap<>();
					String individualTaxType = row.get("individualTaxType").toString();
					String currency = row.get("bll_crncy_cd").toString();

					String itemDescription = Companyitem;
					String item = (deemed == true ? itemDescription.trim() + " (Deemed)" : itemDescription);
					String lineNumber = i + "";
					String lineDescription = row.get("awb_no").toString();
					String itemCode = (("ugx".equals(currency.toLowerCase())) ? "103" : "104");
					String unitOfMeasure = CompanyunitOfMeasure;

					Map<String, Object> Jsoncontent = new HashMap<>();
					Jsoncontent.put("goodsCode", itemCode);
					InterfaceCodeResponses interfacecode1 = new InterfaceCodeResponses("T144", Jsoncontent,
							t110ParsedInvoicesRepo, t109ParsedInvoicesRepo, t109ParsedInvoiceLineDetailsRepo);
					Map returneddecodedcontent = interfacecode1.returnresponceforinterfacecode();
					if ("00".equals(returneddecodedcontent.get("returnCode").toString())) {
						String JSONcontent = returneddecodedcontent.get("decodedString").toString();
						JSONArray myResponse = new JSONArray(JSONcontent);
						if (myResponse.length() > 0) {
							JSONObject service = myResponse.getJSONObject(0);
							unitOfMeasure = service.getString("measureUnit");
						}
					}

					String invoicenumber = row.get("dhl_invce_no").toString();
					String goodsCategoryId = CompanygoodsCategoryId;
					String goodsCategoryName = CompanygoodsCategoryName;

					String qty = "1";
//					String industryCode = "102";
//					String industryCode = invoicenumber.toUpperCase().contains("I") ? "101" : "112";
					String industryCode = invoicenumber.toUpperCase().contains("I") ? "101" : "101";
					double tax = 0;
					String devicenumber = CompanydeviceNo;
					String originalinvoicenumber = row.get("dhl_invce_no").toString();
					if ("".equals(reasonfornote)) {
						reasonfornote = row.get("reasonfornote").toString();
					}
					String grossoninvoice = row.get("total_net").toString().replaceAll(",", "");
					String netoninvoice = row.get("gross").toString().replaceAll(",", "");
					String taxoninvoice = row.get("total_tax").toString().replaceAll(",", "");
					String discountoninvoice = row.get("discount").toString().replaceAll(",", "");
					double net = 0;
					double gross = 0;
					if ("".equals(grossoninvoice)) {
						if (!"".equals(netoninvoice)) {
							gross = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))))
									+ Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(taxoninvoice)))));
						}
					} else {
						gross = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))));
					}
					if ("".equals(netoninvoice)) {
						if (!"".equals(grossoninvoice)) {
							net = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))))
									- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(taxoninvoice)))));
						}
					} else {
						net = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))));
					}
					if ("".equals(taxoninvoice)) {
						if (!"".equals(grossoninvoice) && !"".equals(netoninvoice)) {
							tax = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))))
									- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))));
						}
					} else {
						tax = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(taxoninvoice)))));
					}

					if (!"".equals(discountoninvoice)) {
						net = Double.parseDouble(dt2.format(net
								- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(discountoninvoice)))))));
					}
					// if (!"".equals(discountoninvoice) && !invoicecurrtype.contains("cash")) {
					// net = Double.parseDouble(dt2.format(net
					// -
					// Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(discountoninvoice)))))));
					// }
					if ("vat".equals(taxtype.toLowerCase())) {
						taxRate = 0.18;
						tax = Double.parseDouble(dt2.format(gross - net));
					} else if ("ucclevy".equals(taxtype.toLowerCase())) {
						taxRate = 0;
//						industryCode = "108";
						tax = Double.parseDouble(dt2.format(net * taxRate));
						gross = Double.parseDouble(dt2.format(net + tax));
						tax = Double.parseDouble(dt2.format(gross - net));
					} else if ("ucc+vat".equals(taxtype.toLowerCase())) {
						taxRate = 0.18;
//						industryCode = "108";
						tax = Double.parseDouble(dt2.format(net * taxRate));
						gross = Double.parseDouble(dt2.format(net + tax));
						tax = Double.parseDouble(dt2.format(gross - net));
					} else if ("ucc+vat+vatzero".equals(taxtype.toLowerCase()) && "ucc+vat".equals(individualTaxType)) {
						taxRate = 0.18;
//						industryCode = "108";
						tax = Double.parseDouble(dt2.format(net * taxRate));
						gross = Double.parseDouble(dt2.format(net + tax));
						tax = Double.parseDouble(dt2.format(gross - net));
					} else if ("ucclevy+vatzero".equals(taxtype.toLowerCase())) {
						taxRate = 0;
//						industryCode = "108";
					} else if ("vatzero".equals(taxtype.toLowerCase())) {
						taxRate = 0;
					} else if ("vatzero+vat".equals(taxtype.toLowerCase())) {
						taxRate = 0.18;
					} else if ("vatzero+exempt".equals(taxtype.toLowerCase())) {
						taxRate = 0;
					} else if ("exempt".equals(taxtype.toLowerCase())) {
						taxRate = 0;
					} else if ("vatnotapplicable".equals(taxtype.toLowerCase())) {
						taxRate = 0;
					} else if ("vat+exempt".equals(taxtype.toLowerCase())) {
						taxRate = 0.18;
					} else if ("vat+exempt+vatzero".equals(taxtype.toLowerCase())) {
						taxRate = 0.18;
					} else {
						taxRate = 0.18;
					}
					double unitPrice = gross;
					double total = unitPrice;
					String discountFlag = "2";
					String deemedFlag = (deemed == false ? "2" : "1");
					String exciseFlag = "2";

					String buyerTin = row.get("tx_pyr_reg_cd").toString();
					String foreigner = row.get("foreigner").toString();
					String buyerLegalName = row.get("bla_to_nm").toString();
					String buyerAddress = row.get("orgn_srv_area_nm") + " - " + row.get("orgn_ctry_cd");
					if (row.get("invce_ty_cd").toString().toLowerCase().contains("i")) {
						buyerAddress = row.get("dest_srv_area_nm") + " - " + row.get("dest_ctry_cd");
					}
					String buyerPlaceOfBusi = buyerAddress;
					if (buyerTin != null && !buyerTin.equals(CompanyTinNo)) {
						buyerLegalName = "".equals(ClientLegalName) ? buyerLegalName : ClientLegalName;
						buyerAddress = "".equals(ClientAddress) ? buyerAddress : ClientAddress;
						buyerPlaceOfBusi = buyerAddress;
					}
					String originalInvoiceId = "0000";
					String originalInvoiceNo = "0000";
					String buyerType = "0";
					if (buyerTin != null && buyerTin.equals(CompanyTinNo)) {
						buyerTin = "";
						buyerType = "1";
						paymentMode = "102";
						orderNumber = "1";
					}
					if ("true".equals(foreigner)) {
						buyerType = "2";
						buyerTin = "";
					}
					if (invoicecurrtype.contains("cash")) {
						if (buyerTin != null && buyerTin.equals(CompanyTinNo)) {
							buyerTin = "";
							paymentMode = "102";
						}
					}
					lineDescriptionAndLineNumbers.put("lineDescription", lineDescription);
					lineDescriptionAndLineNumbers.put("lineNumber", lineNumber);
					lineDescriptionAndLineNumbers.put("grossAmount", dt2.format(gross));
					linenumberidentifierandlinenumberstore.add(lineDescriptionAndLineNumbers);
					if (maininforeceived == false) {
						String formattedTime = timefmt.format(new Date());
						String formattedDateTime = row.get("invce_dt").toString() + " " + formattedTime;
						issuedDate = !"".equals(row.get("invce_dt").toString()) ? formattedDateTime : "";
						// issuedDate = !"".equals(row.get("invce_dt").toString()) ?
						// datetimefmt.format(datefmtinvoice.parse(row.get("invce_dt").toString())) :
						// "";

						invoiceTypeString = row.get("invoicetype").toString().toLowerCase();
						invoiceType = "1";
						if (!"".equals(invoiceTypeString) && invoiceTypeString.contains("debit")) {
							invoiceType = "4";
							try {
								T109ParsedInvoices results = t109ParsedInvoicesRepo
										.findByInternalInvoiceNoIgnoreCase(originalinvoicenumber);
								originalInvoiceId = results.getInvoiceId();
								originalInvoiceNo = results.getInvoiceNo();
							} catch (Exception e) {
								e.printStackTrace();
							}
							if ("".equals(originalInvoiceId)) {
								Map<String, Object> Filecontent = new HashMap<>();
								Filecontent.put("originalInvoiceId", originalInvoiceId);
								Filecontent.put("originalInvoiceNo", originalInvoiceNo);
								InterfaceCodeResponses interfacecode = new InterfaceCodeResponses("T108", Filecontent,
										t110ParsedInvoicesRepo, t109ParsedInvoicesRepo,
										t109ParsedInvoiceLineDetailsRepo);
								Map decodedcontent = interfacecode.returnresponceforinterfacecode();
								if ("00".equals(decodedcontent.get("returnCode").toString())) {
									String JSONcontent = decodedcontent.get("decodedString").toString();
									JSONObject myResponse = new JSONObject(JSONcontent);
									JSONObject basicInformation = myResponse.getJSONObject("basicInformation");
									originalInvoiceId = basicInformation.getString("invoiceId");
								}
							}
						} else if (!"".equals(invoiceTypeString) && invoiceTypeString.contains("regular")) {
							invoiceType = "1";
						}
						content = "{\"sellerDetails\": {\"tin\": \"" + CompanyTinNo + "\",\"legalName\": \""
								+ CompanylegalName + "\",\"businessName\": \"" + CompanybusinessName + "\","
								+ "\"address\": \"" + Companyaddress + "\",\"mobilePhone\": \"" + CompanymobilePhone
								+ "\",\"linePhone\": \"" + CompanylinePhone + "\",\"emailAddress\": \""
								+ CompanyemailAddress + "\",\"placeOfBusiness\": \"" + CompanyplaceOfBusiness
								+ "\",\"referenceNo\": \"" + invoicenumber + "\"" + "},\"basicInformation\":{"
								+ (invoicecurrtype.contains("debit")
										? "\"oriInvoiceId\" : \"" + originalInvoiceId + "\""
										: "\"invoiceNo\" : \"" + invoicenumber + "\"")
								+ ",\"deviceNo\": \"" + devicenumber + "\",\"issuedDate\": \"" + issuedDate + "\","
								+ "\"operator\": \"SysToSys\",\"currency\": \"" + currency + "\",\"invoiceType\": \""
								+ invoiceType + "\",\"invoiceKind\": \"1\",\"dataSource\": \"106\"," + "\"invoiceIndustryCode\": \"" + industryCode + "\"" + "},\"buyerDetails\":{"
								+ "\"buyerTin\": \"" + buyerTin + "\",\"buyerLegalName\": \"" + buyerLegalName
								+ "\",\"buyerAddress\": \"" + buyerAddress + "\",\"buyerPlaceOfBusi\": \""
								+ buyerPlaceOfBusi + "\",\"buyerType\": \"" + buyerType + "\"},";
						if (industryCode.equals("104")) {
							content += "\"importServicesSeller\": {" + "\"importBusinessName\": \""
									+ CompanybusinessName + "\"," + "\"importAddress\": \"" + CompanyplaceOfBusiness
									+ "\"," + "\"importInvoiceDate\": \"" + issuedDate.split(" ")[0] + "\","
									+ "\"importEmailAddress\": \"" + CompanyemailAddress + "\","
									+ "\"importContactNumber\": \"" + CompanymobilePhone + "\"},";
						}
						content += "\"goodsDetails\": [";
						maininforeceived = true;
					}
					if (i > 0) {
						content = content + ",";
					}

					content = content + "{" + "\"item\": \"" + (deemed == true ? item + " (Deemed)" : item) + "\","
							+ "\"itemCode\": \"" + itemCode + "\"," + "\"qty\": \"" + qty + "\","
							+ "\"unitOfMeasure\": \"" + unitOfMeasure + "\"," + "\"unitPrice\": \""
							+ ("ucclevy".equals(individualTaxType) ? dt2.format(net) :dt2.format(unitPrice)) + "\"," + "\"total\": \""
							+ ("ucclevy".equals(individualTaxType) ? dt2.format(net) : dt2.format(total)) + "\","
							+ "\"taxRate\": \""
							+ (!"exempt".equals(individualTaxType)
									? (!"vatzero".equals(individualTaxType) ? (taxRate <= 0 ? "0" : taxRate) : "0")
									: "-")
							+ "\"," + "\"tax\": \"" + ("ucclevy+vatzero".equals(taxtype.toLowerCase()) ? "0"
									: (tax <= 0 ? "0" : dt2.format(tax)))
							+ "\",";

					content = content + "\"discountTotal\": \"\"," + "\"orderNumber\": \"" + i + "\","
							+ "\"discountFlag\": \"" + discountFlag + "\"," + "\"deemedFlag\": \"" + deemedFlag + "\","
							+ "\"exciseFlag\": \"" + exciseFlag + "\"," + "\"goodsCategoryId\": \"" + goodsCategoryId
							+ "\"," + "\"goodsCategoryName\": \"" + goodsCategoryName + "\"" + "}";
					totaltax = Double.parseDouble(dt2.format(totaltax + tax));
					totalgross = Double.parseDouble(dt2.format(totalgross + gross));
					totalnet = Double.parseDouble(dt2.format(totalnet + net));
					if ("ucclevy+vatzero".equals(taxtype.toLowerCase()) && tax == 0) {
						nettosubtract = Double.parseDouble(dt2.format(nettosubtract + net));
						grosstosubtract = Double.parseDouble(dt2.format(grosstosubtract + gross));
					}
					switch (individualTaxType) {
					case "vat":
						totalnetvat = Double.parseDouble(dt2.format(totalnetvat + net));
						totalgrossvat = Double.parseDouble(dt2.format(totalgrossvat + gross));
						break;
					case "exempt":
						totalnetexempt = Double.parseDouble(dt2.format(totalnetexempt + net));
						totalgrossexempt = Double.parseDouble(dt2.format(totalgrossexempt + gross));
						break;
					case "vatzero":
						totalnetzerorate = Double.parseDouble(dt2.format(totalnetzerorate + net));
						totalgrosszerorate = Double.parseDouble(dt2.format(totalgrosszerorate + gross));
						break;
					case "ucclevy":
						totalnetucclevy = Double.parseDouble(dt2.format(totalnetucclevy + net));
						totalgrossucclevy = Double.parseDouble(dt2.format(totalgrossucclevy + gross));
						break;
					case "vatnotapplicable":
						totalnetvatnotapplicable = Double.parseDouble(dt2.format(totalnetvatnotapplicable + net));
						totalgrossvatnotapplicable = Double.parseDouble(dt2.format(totalgrossvatnotapplicable + gross));
						break;
					case "ucc+vat":
						totalnetvat = Double.parseDouble(dt2.format(totalnetvat + net));
						totalgrossvat = Double.parseDouble(dt2.format(totalgrossvat + (net * 1.18)));
						totalnetucclevy = Double.parseDouble(dt2.format(totalnetucclevy + 0));
						totalgrossucclevy = Double.parseDouble(dt2.format(totalgrossucclevy + (net * 0.02)));
						break;
					case "ucclevy+vatzero":
						totalnetzerorate = Double.parseDouble(dt2.format(totalnetzerorate + net));
						totalgrosszerorate = Double.parseDouble(dt2.format(totalgrosszerorate + gross));
						totalnetucclevy = Double.parseDouble(dt2.format(totalnetucclevy + 0));
						totalgrossucclevy = Double.parseDouble(dt2.format(totalgrossucclevy + (net * 0.02)));
						break;
					}
					i++;
				}
				content = content + "],\"taxDetails\": [";

				if ("vat".equals(taxtype.toLowerCase())) {
					if (deemed) {
						content = content + "{" + "\"taxCategory\": \"Deemed\"," + "\"taxCategoryCode\":\"04\",";
					} else {
						content = content + "{" + "\"taxCategory\": \"Standard\"," + "\"taxCategoryCode\":\"01\",";
					}
					content = content + "\"netAmount\": \"" + dt2.format(totalnet) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"" + dt2.format(totaltax)
							+ "\"," + "\"grossAmount\": \"" + dt2.format(totalgross) + "\","
							+ "\"taxRateName\": \"VAT\"" + "}]," + "\"summary\":{" + "\"netAmount\": \""
							+ dt2.format(totalnet) + "\"," + "\"taxAmount\": \"" + dt2.format((totalnet * taxRate))
							+ "\"," + "\"grossAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * taxRate))))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * taxRate))))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("vatnotapplicable".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"VAT Not Applicable\"," + "\"taxCategoryCode\":\"11\","
							+ "\"netAmount\": \"" + dt2.format(totalnet) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \""
							+ dt2.format(totalnet) + "\"," + "\"taxRateName\": \"VAT Not Applicable\"" + "}],"
							+ "\"summary\":{" + "\"netAmount\": \"" + dt2.format(totalnet) + "\"," + "\"taxAmount\": \""
							+ dt2.format((totalnet * 0)) + "\"," + "\"grossAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("ucclevy+vatzero".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\","
							+ "\"netAmount\": \"" + dt2.format(totalnetzerorate+totalnetucclevy) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \""
							+ dt2.format(totalnetzerorate+totalnetucclevy) + "\"," + "\"taxRateName\": \"zero-rated\"" + "},{"
							+ "\"taxCategory\": \"UCC Levy\"," + "\"taxCategoryCode\":\"09\"," + "\"netAmount\": \"" 
							+ dt2.format(((totalnetucclevy) * 0.02)) + "\"," + "\"taxRate\": \"0\","
							+ "\"taxAmount\": \"0\","
							+ "\"grossAmount\": \"" + dt2.format(((totalnetucclevy) * 0.02)) + "\","
							+ "\"taxRateName\": \"UCC LEVY\"" + "}]," + "\"summary\":{" + "\"netAmount\": \""
							+ dt2.format((totalgrosszerorate + totalgrossucclevy)) + "\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \""
							+ dt2.format((totalgrosszerorate + totalgrossucclevy))
							+ "\"," + "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\""
							+ "},\"payWay\": [{" + "\"paymentMode\": \"107\"," + "\"paymentAmount\": \""
							+ dt2.format((totalgrosszerorate + totalgrossucclevy))
							+ "\"," + "\"orderNumber\": \"6\"" + "}]";
				} else if ("ucc+vat+vatzero".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Standard\"," + "\"taxCategoryCode\":\"01\","
							+ "\"netAmount\": \"" + dt2.format(totalnetvat) + "\"," + "\"taxRate\": \"0.18\","
							+ "\"taxAmount\": \"" + dt2.format((totalgrossvat - totalnetvat)) + "\","
							+ "\"grossAmount\": \"" + dt2.format(totalgrossvat) + "\"," + "\"taxRateName\": \"VAT\""
							+ "},{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\"," + "\"netAmount\": \""
							+ dt2.format(totalnetzerorate+totalnetucclevy) + "\"," + "\"taxRate\": \"0\"," + "\"taxAmount\": \"0\","
							+ "\"grossAmount\": \"" + dt2.format(totalgrosszerorate+totalnetucclevy) + "\","
							+ "\"taxRateName\": \"zero-rated\"" + "},{" + "\"taxCategory\": \"UCC Levy\","
							+ "\"taxCategoryCode\":\"09\"," + "\"netAmount\": \""
							+ dt2.format((totalgrossucclevy - totalnetucclevy)) + "\"," 
							+ "\"taxAmount\": \"0\","+ "\"taxRate\": \"0\"," + "\"grossAmount\": \""
							+ dt2.format((totalgrossucclevy - totalnetucclevy)) + "\"," + "\"taxRateName\": \"UCC LEVY\"" + "}],"
							+ "\"summary\":{" + "\"netAmount\": \""
							+ dt2.format((totalnetzerorate + totalnetvat + totalgrossucclevy)) + "\","
							+ "\"taxAmount\": \""
							+ dt2.format((totalgrossvat - totalnetvat))+ "\"," + "\"grossAmount\": \""
							+ dt2.format((totalgrosszerorate + totalgrossvat + totalgrossucclevy)) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"" + paymentMode + "\"," + "\"paymentAmount\": \""
							+ dt2.format((totalgrosszerorate + totalgrossvat + totalgrossucclevy)) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("ucclevy".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \""
							+ ((taxRate == 0.0 || taxRate == 0) ? "Zero" : "Standard") + "\","
							+ "\"taxCategoryCode\": \"" + ((taxRate == 0.0 || taxRate == 0) ? "02" : "01") + "\","
							+ "\"netAmount\": \"" + dt2.format(totalnet) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"" + dt2.format(totaltax)
							+ "\"," + "\"grossAmount\": \"" + dt2.format(totalgross) + "\"," + "\"taxRateName\": \""
							+ ((taxRate == 0.0 || taxRate == 0) ? "zero-rated" : "VAT") + "\"" + "},{"
							+ "\"taxCategory\": \"UCC Levy\"," + "\"taxCategoryCode\":\"09\"," + "\"netAmount\": \""
							+ dt2.format((totalnet * 0.02)) + "\"," + "\"taxAmount\": \"0\"," + "\"taxRate\": \"0\"," 
							+ "\"grossAmount\": \""
							+ dt2.format((totalnet * 0.02)) + "\"," + "\"taxRateName\": \"UCC LEVY\"" + "}],"
							+ "\"summary\":{" + "\"netAmount\": \"" + dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0.02))))) + "\"," 
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0.02))))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0.02))))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("ucc+vat".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Standard\"," + "\"taxCategoryCode\":\"01\","
							+ "\"netAmount\": \"" + dt2.format(totalnet) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"" + dt2.format(totaltax)
							+ "\"," + "\"grossAmount\": \"" + dt2.format(totalgross) + "\","
							+ "\"taxRateName\": \"VAT\"" + "},{" + "\"taxCategory\": \"UCC Levy\","
							+ "\"taxCategoryCode\":\"09\"," + "\"netAmount\": \""
							+ dt2.format((totalnet * 0.02)) + "\"," + "\"taxAmount\": \"0\","+ "\"taxRate\": \"0\"," 
							+ "\"grossAmount\": \""
							+ dt2.format((totalnet * 0.02)) + "\"," + "\"taxRateName\": \"UCC LEVY\"" + "}],";
					content = content + "\"summary\":{" + "\"netAmount\": \"" + dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0.02))))) + "\","
							+ "\"taxAmount\": \""
							+ dt2.format(totaltax) + "\","
							+ "\"grossAmount\": \""
							+ dt2.format(totalgross + Double.parseDouble(dt2.format(totalnet * 0.02))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \""
							+ dt2.format(totalgross + Double.parseDouble(dt2.format(totalnet * 0.02))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("vatzero".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\","
							+ "\"netAmount\": \"" + dt2.format(totalnet) + "\"," + "\"taxRate\": \""
							+ (taxRate <= 0 ? "0" : taxRate) + "\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \""
							+ dt2.format(totalnet) + "\"," + "\"taxRateName\": \"zero-rated\"" + "}]," + "\"summary\":{"
							+ "\"netAmount\": \"" + dt2.format(totalnet) + "\"," + "\"taxAmount\": \""
							+ dt2.format((totalnet * 0)) + "\"," + "\"grossAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("vatzero+vat".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\","
							+ "\"netAmount\": \"" + dt2.format(totalnetzerorate) + "\"," + "\"taxRate\": \"0\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"" + dt2.format(totalnetzerorate) + "\","
							+ "\"taxRateName\": \"zero-rated\"" + "},{" + "\"taxCategory\": \"Standard\","
							+ "\"taxCategoryCode\":\"01\"," + "\"netAmount\": \"" + dt2.format(totalnetvat) + "\","
							+ "\"taxRate\": \"0.18\"," + "\"taxAmount\": \"" + dt2.format((totalnetvat * 0.18)) + "\","
							+ "\"grossAmount\": \""
							+ dt2.format((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18))))) + "\","
							+ "\"taxRateName\": \"VAT\"" + "}]," + "\"summary\":{" + "\"netAmount\": \""
							+ dt2.format((totalnetzerorate + totalnetvat)) + "\"," + "\"taxAmount\": \""
							+ dt2.format((totalnetvat * 0.18)) + "\"," + "\"grossAmount\": \""
							+ dt2.format(totalnetzerorate + Double.parseDouble(
									dt2.format(((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18))))))))
							+ "\"," + "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\""
							+ "},\"payWay\": [{" + "\"paymentMode\": \"" + paymentMode + "\"," + "\"paymentAmount\": \""
							+ dt2.format((totalnetzerorate + Double.parseDouble(dt2
									.format(((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18)))))))))
							+ "\"," + "\"orderNumber\": \"" + orderNumber + "\"" + "}]";
				} else if ("exempt".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Exempt\"," + "\"taxCategoryCode\":\"03\","
							+ "\"netAmount\": \"" + dt2.format(totalnet) + "\"," + "\"taxRate\": \"-\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"" + dt2.format(totalnet) + "\","
							+ "\"taxRateName\": \"Exempt\"" + "}]," + "\"summary\":{" + "\"netAmount\": \""
							+ dt2.format(totalnet) + "\"," + "\"taxAmount\": \"" + dt2.format((totalnet * 0)) + "\","
							+ "\"grossAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"107\"," + "\"paymentAmount\": \""
							+ dt2.format((totalnet + Double.parseDouble(dt2.format((totalnet * 0))))) + "\","
							+ "\"orderNumber\": \"6\"" + "}]";
				} else if ("vat+exempt".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Exempt\"," + "\"taxCategoryCode\":\"03\","
							+ "\"netAmount\": \"" + dt2.format(totalnetexempt) + "\"," + "\"taxRate\": \"-\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"" + dt2.format(totalnetexempt) + "\","
							+ "\"taxRateName\": \"Exempt\"" + "},{" + "\"taxCategory\": \"Standard\","
							+ "\"taxCategoryCode\":\"01\"," + "\"netAmount\": \"" + dt2.format(totalnetvat) + "\","
							+ "\"taxRate\": \"0.18\"," + "\"taxAmount\": \"" + dt2.format((totalnetvat * 0.18)) + "\","
							+ "\"grossAmount\": \""
							+ dt2.format((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18))))) + "\","
							+ "\"taxRateName\": \"VAT\"" + "}]," + "\"summary\":{" + "\"netAmount\": \""
							+ dt2.format((totalnetexempt + totalnetvat)) + "\"," + "\"taxAmount\": \""
							+ dt2.format((totalnetvat * 0.18)) + "\"," + "\"grossAmount\": \""
							+ dt2.format(totalnetexempt + Double.parseDouble(
									dt2.format(((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18))))))))
							+ "\"," + "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\""
							+ "},\"payWay\": [{" + "\"paymentMode\": \"" + paymentMode + "\"," + "\"paymentAmount\": \""
							+ dt2.format((totalnetexempt + Double.parseDouble(dt2
									.format(((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18)))))))))
							+ "\"," + "\"orderNumber\": \"" + orderNumber + "\"" + "}]";
				} else if ("vat+exempt+vatzero".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\","
							+ "\"netAmount\": \"" + dt2.format(totalnetzerorate) + "\"," + "\"taxRate\": \"0\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"" + dt2.format(totalnetzerorate) + "\","
							+ "\"taxRateName\": \"zero-rated\"" + "},{" + "\"taxCategory\": \"Standard\","
							+ "\"taxCategoryCode\":\"01\"," + "\"netAmount\": \"" + dt2.format(totalnetvat) + "\","
							+ "\"taxRate\": \"0.18\"," + "\"taxAmount\": \"" + dt2.format((totalnetvat * 0.18)) + "\","
							+ "\"grossAmount\": \""
							+ dt2.format((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18))))) + "\","
							+ "\"taxRateName\": \"VAT\"" + "},{" + "\"taxCategory\": \"Exempt\","
							+ "\"taxCategoryCode\":\"03\"," + "\"netAmount\": \"" + dt2.format(totalnetexempt) + "\","
							+ "\"taxRate\": \"-\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \""
							+ dt2.format(totalnetexempt) + "\"," + "\"taxRateName\": \"Exempt\"" + "}],"
							+ "\"summary\":{" + "\"netAmount\": \""
							+ dt2.format((totalnetzerorate + totalnetvat + totalnetexempt)) + "\","
							+ "\"taxAmount\": \"" + dt2.format((totalnetvat * 0.18)) + "\"," + "\"grossAmount\": \""
							+ dt2.format(totalnetzerorate + totalnetexempt
									+ Double.parseDouble(dt2.format(
											((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18))))))))
							+ "\"," + "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\""
							+ "},\"payWay\": [{" + "\"paymentMode\": \"" + paymentMode + "\"," + "\"paymentAmount\": \""
							+ dt2.format((totalnetzerorate + totalnetexempt
									+ Double.parseDouble(dt2.format(
											((totalnetvat + Double.parseDouble(dt2.format((totalnetvat * 0.18)))))))))
							+ "\"," + "\"orderNumber\": \"" + orderNumber + "\"" + "}]";
				} else if ("vatzero+exempt".equals(taxtype.toLowerCase())) {
					content = content + "{" + "\"taxCategory\": \"Zero\"," + "\"taxCategoryCode\":\"02\","
							+ "\"netAmount\": \"" + dt2.format(totalnetzerorate) + "\"," + "\"taxRate\": \"0\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"" + dt2.format(totalnetzerorate) + "\","
							+ "\"taxRateName\": \"zero-rated\"" + "},{" + "\"taxCategory\": \"Exempt\","
							+ "\"taxCategoryCode\":\"03\"," + "\"netAmount\": \"" + dt2.format(totalnetexempt) + "\","
							+ "\"taxRate\": \"-\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \""
							+ dt2.format(totalnetexempt) + "\"," + "\"taxRateName\": \"Exempt\"" + "}],"
							+ "\"summary\":{" + "\"netAmount\": \"" + dt2.format((totalnetzerorate + totalnetexempt))
							+ "\"," + "\"taxAmount\": \"" + dt2.format(((totalnetzerorate + totalnetexempt) * 0))
							+ "\"," + "\"grossAmount\": \"" + dt2.format(totalnetzerorate + totalnetexempt) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"" + paymentMode + "\"," + "\"paymentAmount\": \""
							+ dt2.format((totalnetzerorate + totalnetexempt)) + "\"," + "\"orderNumber\": \""
							+ orderNumber + "\"" + "}]";
				}
				if (invoicecurrtype.contains("debit")) {
					content = content + ",\"extend\": {" + "\"reason\": \"" + reasonfornote + "\","
							+ "\"reasonCode\": \"102\"" + "}}";

				} else {
					content = content + "}";
				}
			} else if (!"".equals(invoicecurrtype) && invoicecurrtype.contains("duty")) {
				double totalnetzerorate = 0;
				double totalnetvat = 0;
				String buyerType = "0";
				for (Map row : rows) {
					String item = "Reimbursement";
					String individualTaxType = row.get("individualTaxType").toString();
					String currency = row.get("bll_crncy_cd").toString();
					String itemCode = (("ugx".equals(currency.toLowerCase())) ? "107" : "108");
					String qty = "1";
					String unitOfMeasure = CompanyunitOfMeasure;
//					String industryCode = "102";
					String industryCode = "101";
					String invoicenumber = row.get("dhl_invce_no").toString();
					double tax = 0;
					String devicenumber = CompanydeviceNo;
					String grossoninvoice = row.get("total_net").toString().replaceAll(",", "");
					String netoninvoice = row.get("gross").toString().replaceAll(",", "");
					String taxoninvoice = row.get("total_tax").toString().replaceAll(",", "");
					String discountoninvoice = row.get("discount").toString().replaceAll(",", "");
					double net = 0;
					double gross = 0;

					if ("".equals(grossoninvoice)) {
						if (!"".equals(netoninvoice)) {
							gross = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))))
									+ Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(taxoninvoice)))));
						}
					} else {
						gross = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))));
					}
					if ("".equals(netoninvoice)) {
						if (!"".equals(grossoninvoice)) {
							net = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))))
									- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(taxoninvoice)))));
						}
					} else {
						net = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))));
					}
					if ("".equals(taxoninvoice)) {
						if (!"".equals(grossoninvoice) && !"".equals(netoninvoice)) {
							tax = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(grossoninvoice)))))
									- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(netoninvoice)))));
						}
					}
					if (!"".equals(discountoninvoice)) {
						net = Double.parseDouble(dt2.format(net
								- Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(discountoninvoice)))))));
					}
					taxRate = 0.18;

					tax = Double.parseDouble(dt2.format(gross - net));
					double unitPrice = gross;
					double total = unitPrice;
					// double discount = 0;
					// if (!"".equals(discountoninvoice)) {
					// discount =
					// Double.parseDouble(dt2.format(Math.abs((Double.parseDouble(row.get("discount").toString().replaceAll(",",
					// ""))))));
					// }
					// String discountTotal = (discount > 0 ? "-" + discount : "");
					String discountFlag = "2";
					String deemedFlag = "2";
					String exciseFlag = "2";
					String goodsCategoryId = "96010101";
					String goodsCategoryName = "Reimbursements of Expense";

					String buyerTin = row.get("tx_pyr_reg_cd").toString();
					String buyerLegalName = row.get("cnsgnor_nm").toString();
					if (row.get("invce_ty_cd").toString().toLowerCase().contains("i")) {
						buyerLegalName = row.get("cnsgnee_nm").toString();
					}
					String buyerAddress = row.get("orgn_srv_area_nm") + " - " + row.get("orgn_ctry_cd");
					if (row.get("invce_ty_cd").toString().toLowerCase().contains("i")) {
						buyerAddress = row.get("dest_srv_area_nm") + " - " + row.get("dest_ctry_cd");
					}
					String buyerPlaceOfBusi = buyerAddress;
					if (buyerTin != null && !buyerTin.equals(CompanyTinNo)) {
						buyerLegalName = "".equals(ClientLegalName) ? buyerLegalName : ClientLegalName;
						buyerAddress = "".equals(ClientAddress) ? buyerAddress : ClientAddress;
						buyerPlaceOfBusi = buyerAddress;
					} else if (buyerTin != null && buyerTin.equals(CompanyTinNo)) {
						buyerTin = "";
						buyerType = "1";
					}
					if (row.get("invce_sub_ty_cd").toString().toLowerCase().contains("c")) {
						buyerType = "1";
					}

					if (maininforeceived == false) {
						String formattedTime = timefmt.format(new Date());
						String formattedDateTime = row.get("invce_dt").toString() + " " + formattedTime;
						issuedDate = !"".equals(row.get("invce_dt").toString()) ? formattedDateTime : "";
						// issuedDate = !"".equals(row.get("invce_dt").toString()) ?
						// datetimefmt.format(datefmtinvoice.parse(row.get("invce_dt").toString())) :
						// "";

						invoiceTypeString = row.get("invoicetype").toString().toLowerCase();
						invoiceType = "1";
						if (!"".equals(invoiceTypeString) && invoiceTypeString.contains("debit")) {
							invoiceType = "4";
						} else if (!"".equals(invoiceTypeString) && invoiceTypeString.contains("regular")) {
							invoiceType = "1";
						}
						content = "{\"sellerDetails\": {\"tin\": \"" + CompanyTinNo + "\",\"legalName\": \""
								+ CompanylegalName + "\",\"businessName\": \"" + CompanybusinessName + "\","
								+ "\"address\": \"" + Companyaddress + "\",\"mobilePhone\": \"" + CompanymobilePhone
								+ "\",\"linePhone\": \"" + CompanylinePhone + "\",\"emailAddress\": \""
								+ CompanyemailAddress + "\",\"placeOfBusiness\": \"" + CompanyplaceOfBusiness
								+ "\",\"referenceNo\": \"" + invoicenumber + "\""
								+ "},\"basicInformation\":{\"invoiceNo\" : \"" + invoicenumber + "\",\"deviceNo\": \""
								+ devicenumber + "\",\"issuedDate\": \"" + issuedDate + "\","
								+ "\"operator\": \"dhl_operator\",\"currency\": \"" + currency
								+ "\",\"invoiceType\": \"" + invoiceType
								+ "\",\"invoiceKind\": \"1\",\"dataSource\": \"106\",\"invoiceIndustryCode\": \""
								+ industryCode + "\"" + "},\"buyerDetails\":{" + "\"buyerTin\": \"" + buyerTin
								+ "\",\"buyerLegalName\": \"" + buyerLegalName + "\",\"buyerAddress\": \""
								+ buyerAddress + "\",\"buyerPlaceOfBusi\": \"" + buyerPlaceOfBusi
								+ "\",\"buyerType\": \"" + buyerType + "\"},";
						if (industryCode.equals("104")) {
							content += "\"importServicesSeller\": {" + "\"importBusinessName\": \""
									+ CompanybusinessName + "\"," + "\"importAddress\": \"" + CompanyplaceOfBusiness
									+ "\"," + "\"importInvoiceDate\": \"" + issuedDate.split(" ")[0] + "\","
									+ "\"importEmailAddress\": \"" + CompanyemailAddress + "\","
									+ "\"importContactNumber\": \"" + CompanymobilePhone + "\"},";
						}
						content += "\"goodsDetails\": [";
						maininforeceived = true;
					}
					if (i > 0) {
						content = content + ",";
					}
					if (individualTaxType.equals("vatzero")) {
						String itemDescription = Companyitem;
						item = (deemed == true ? itemDescription.trim() + " (Deemed)" : itemDescription);
						itemCode = (("ugx".equals(currency.toLowerCase())) ? "103" : "104");
						unitOfMeasure = CompanyunitOfMeasure;
						goodsCategoryId = CompanygoodsCategoryId;
						goodsCategoryName = CompanygoodsCategoryName;
					}
					content = content + "{" + "\"item\": \"" + item + "\"," + "\"itemCode\": \"" + itemCode + "\","
							+ "\"qty\": \"" + qty + "\"," + "\"unitOfMeasure\": \"" + unitOfMeasure + "\","
							+ "\"unitPrice\": \"" + dt2.format(unitPrice) + "\"," + "\"total\": \"" + dt2.format(total)
							+ "\"," + "\"taxRate\": \""
							+ (!"exempt".equals(individualTaxType)
									? (!"vatzero".equals(individualTaxType) ? (taxRate <= 0 ? "0" : taxRate) : "0")
									: "-")
							+ "\"," + "\"tax\": \"" + ("ucclevy+vatzero".equals(taxtype.toLowerCase()) ? "0"
									: (tax <= 0 ? "0" : dt2.format(tax)))
							+ "\",";

					content = content + "\"discountTotal\": \"\"," + "\"orderNumber\": \"" + i + "\","
							+ "\"discountFlag\": \"" + discountFlag + "\"," + "\"deemedFlag\": \"" + deemedFlag + "\","
							+ "\"exciseFlag\": \"" + exciseFlag + "\"," + "\"goodsCategoryId\": \"" + goodsCategoryId
							+ "\"," + "\"goodsCategoryName\": \"" + goodsCategoryName + "\"" + "}";
					totaltax = Double.parseDouble(dt2.format(totaltax + tax));
					totalgross = Double.parseDouble(dt2.format(totalgross + gross));
					totalnet = Double.parseDouble(dt2.format(totalnet + net));
					if (tax > 0) {
						totalnetvat = Double.parseDouble(dt2.format(totalnetvat + net));
					} else {
						totalnetzerorate = Double.parseDouble(dt2.format(totalnetzerorate + net));
					}

					i++;
				}
				if (totalnetvat > 0 && totalnetzerorate == 0) {

					content = content + "],\"taxDetails\": [{" + "\"taxCategory\": \"Standard\","
							+ "\"taxCategoryCode\":\"01\"," + "\"netAmount\": \"" + dt2.format(totalnetvat) + "\","
							+ "\"taxRate\": \"0.18\"," + "\"taxAmount\": \"" + dt2.format(totaltax) + "\","
							+ "\"grossAmount\": \""
							+ dt2.format((totalnetvat + Double.parseDouble(dt2.format(totaltax)))) + "\","
							+ "\"taxRateName\": \"VAT\"" + "}]," + "\"summary\":{" + "\"netAmount\": \""
							+ dt2.format(totalnetvat) + "\"," + "\"taxAmount\": \"" + dt2.format(totaltax) + "\","
							+ "\"grossAmount\": \""
							+ dt2.format((totalnetvat + Double.parseDouble(dt2.format(totaltax)))) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"" + ("1".equals(buyerType) ? "102" : "107") + "\","
							+ "\"paymentAmount\": \""
							+ dt2.format((totalnetvat + Double.parseDouble(dt2.format(totaltax)))) + "\","
							+ "\"orderNumber\": \"" + ("1".equals(buyerType) ? "1" : "6") + "\"" + "}]}";
				} else if (totalnetzerorate > 0 && totalnetvat == 0) {

					content = content + "],\"taxDetails\": [{" + "\"taxCategory\": \"Zero\","
							+ "\"taxCategoryCode\":\"02\"," + "\"netAmount\": \"" + dt2.format(totalnetzerorate) + "\","
							+ "\"taxRate\": \"0\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \""
							+ dt2.format(totalnetzerorate) + "\"," + "\"taxRateName\": \"zero-rated\"" + "}],"
							+ "\"summary\":{" + "\"netAmount\": \"" + dt2.format(totalnetzerorate) + "\","
							+ "\"taxAmount\": \"0\"," + "\"grossAmount\": \"" + dt2.format(totalnetzerorate) + "\","
							+ "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\"" + "},\"payWay\": [{"
							+ "\"paymentMode\": \"" + ("1".equals(buyerType) ? "102" : "107") + "\","
							+ "\"paymentAmount\": \"" + dt2.format(totalnetzerorate) + "\"," + "\"orderNumber\": \""
							+ ("1".equals(buyerType) ? "1" : "6") + "\"" + "}]}";
				} else if (totalnetvat > 0 && totalnetzerorate > 0) {
					content = content + "],\"taxDetails\": [{" + "\"taxCategory\": \"Zero\","
							+ "\"taxCategoryCode\":\"02\"," + "\"netAmount\": \"" + dt2.format(totalnetzerorate) + "\","
							+ "\"taxRate\": \"0\"," + "\"taxAmount\": \"0\"," + "\"grossAmount\": \""
							+ dt2.format(totalnetzerorate) + "\"," + "\"taxRateName\": \"zero-rated\"" + "},{"
							+ "\"taxCategory\": \"Standard\"," + "\"taxCategoryCode\":\"01\"," + "\"netAmount\": \""
							+ dt2.format(totalnetvat) + "\"," + "\"taxRate\": \"0.18\"," + "\"taxAmount\": \""
							+ dt2.format(totaltax) + "\"," + "\"grossAmount\": \""
							+ dt2.format((totalnetvat + Double.parseDouble(dt2.format(totaltax)))) + "\","
							+ "\"taxRateName\": \"VAT\"" + "}]," + "\"summary\":{" + "\"netAmount\": \""
							+ dt2.format((totalnetzerorate + totalnetvat)) + "\"," + "\"taxAmount\": \""
							+ dt2.format(totaltax) + "\"," + "\"grossAmount\": \""
							+ dt2.format(
									(totalnetzerorate + ((totalnetvat + Double.parseDouble(dt2.format(totaltax))))))
							+ "\"," + "\"itemCount\": \"" + rows.size() + "\"," + "\"modeCode\": \"0\""
							+ "},\"payWay\": [{" + "\"paymentMode\": \"" + ("1".equals(buyerType) ? "102" : "107")
							+ "\"," + "\"paymentAmount\": \""
							+ dt2.format(
									(totalnetzerorate + ((totalnetvat + Double.parseDouble(dt2.format(totaltax))))))
							+ "\"," + "\"orderNumber\": \"" + ("1".equals(buyerType) ? "1" : "6") + "\"" + "}]}";
				}
			}
		}
		return content;
	}

	private String gett121JSON() throws ParseException {
		String content = "";
		if (CompanyfileType.equals(filetype)) {
			content = "{" + "\"currency\": \"USD\"," + "\"issueDate\": \"" + datefmtinvoice.format(new Date()) + "\""
					+ "}";
		}
		return content;
	}
}
