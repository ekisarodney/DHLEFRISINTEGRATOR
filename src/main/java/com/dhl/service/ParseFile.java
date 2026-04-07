package com.dhl.service;

import static com.dhl.config.Constants.CompanyTinNo;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author ekisa
 */
public class ParseFile {

	private final String filePath;
	SimpleDateFormat datefmt = new SimpleDateFormat("dd-MM-yyyy");
	SimpleDateFormat timefmt = new SimpleDateFormat("HH:mm:ss");
	DecimalFormat dt2 = new DecimalFormat("#.##");
	String taxtype = "";

	public ParseFile(String filePath) throws IOException {
		this.filePath = filePath;
	}

	public Map<String, Object> parsefiletojson() throws IOException {
		BufferedReader reader = null;

		Map<String, Object> invoicenumbers = new HashMap<>();
		Map<String, Object> Tablecontent = new HashMap<>();
		List<Map> tableRows = new ArrayList<>();
		Map<String, Object> Invoicecontent = new HashMap<>();
		String interfaceCode = "";
		String invoicetype = "";
		String foreigner = "false";
		Boolean Tingiven = false;
		try {
			Path inputFile = Paths.get(filePath);
			reader = Files.newBufferedReader(inputFile, Charset.defaultCharset());
			String lineFromFile = "";
			int i = 0;
			while ((lineFromFile = reader.readLine()) != null) {
				String tinno = "";
				i++;
				Tablecontent = new HashMap<>();
				String[] linecontent = lineFromFile.split("\\|");

				// Code to skip lines with tax adjustment
				if (invoicenumbers.containsKey(linecontent[1])) {
					if ("0".equals(linecontent[50])) {
						continue;
					}
				} else {
					if ("0".equals(linecontent[50])) {
						continue;
					} else {
						invoicenumbers.put(linecontent[1], linecontent[1]);
					}
				}

				Tablecontent.put("seqId", linecontent[0].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("awb_no", linecontent[1].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("bll_accnt_no", linecontent[2].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("bla_to_nm", linecontent[3].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("bll_ctry_cd", linecontent[4].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("dhl_invce_no", linecontent[5].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("invce_dt", linecontent[6].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("piece_qt", linecontent[7].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("wght_qt", linecontent[8].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("wght_cd", linecontent[9].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("prdct_cd", linecontent[10].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("prdct_descr", linecontent[11].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("shpr_ref_tx", linecontent[12].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("cnsgnor_nm", linecontent[13].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("cnsgnor_cntct_nm", linecontent[14].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("cnsgnee_nm", linecontent[15].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("cnsgnee_cntct_nm", linecontent[16].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("orgn_srv_area_cd", linecontent[17].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("orgn_srv_area_nm", linecontent[18].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("orgn_ctry_cd", linecontent[19].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("dest_srv_area_cd", linecontent[20].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("dest_srv_area_nm", linecontent[21].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("dest_ctry_cd", linecontent[22].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("shp_dt", linecontent[23].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("bll_crncy_cd", linecontent[24].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("freight_charges", linecontent[25].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("freight_discount", linecontent[26].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("freight_tax", linecontent[27].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("insr_charges", linecontent[28].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("insr_discount", linecontent[29].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("insr_tax", linecontent[30].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("fuel_charges", linecontent[31].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("fuel_discount", linecontent[32].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("fuel_tax", linecontent[33].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("other_charges", linecontent[34].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("other_discount", linecontent[35].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("other_tax", linecontent[36].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("hfee_charges", linecontent[37].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("hfee_discount", linecontent[38].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("hfee_tax", linecontent[39].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("total_tax", linecontent[40].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("total_net", linecontent[41].replaceAll("[\\\\/,\"]|'", ""));
				if (linecontent[42].toLowerCase().trim().matches("^[0-9]+$")) {
					tinno = linecontent[42].trim();
					Tablecontent.put("tx_pyr_reg_cd", tinno);
					Tingiven = true;
				}
				Tablecontent.put("invce_ty_cd", linecontent[43].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("invce_sub_ty_cd", linecontent[44].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("non_txbl_yn", linecontent[45].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("tax_group_cd", linecontent[46].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("dhl_contact_person", linecontent[47].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("dhl_contact_email_ad", linecontent[48].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("dhl_contact_no", linecontent[49].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("gross", linecontent[50].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("discount", linecontent[51].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("vat_pct", linecontent[52].replaceAll("[\\\\/,\"]|'", ""));
				Tablecontent.put("invce_src_cd", linecontent[53].replaceAll("[\\\\/,\"]|'", ""));
				if (linecontent.length >= 55) {
					Tablecontent.put("orig_dhl_invce_no", linecontent[54].replaceAll("[\\\\/,\"]|'", ""));
				} else {
					Tablecontent.put("orig_dhl_invce_no", "");
				}
				if (linecontent.length >= 56) {
					Tablecontent.put("reasonfornote", linecontent[55].replaceAll("[\\\\/,\"]|'", ""));
				} else {
					Tablecontent.put("reasonfornote", "");
				}
				Double tax = Double.parseDouble(dt2.format((Math.abs(Double.parseDouble(linecontent[40])))));
				if (linecontent[44].toLowerCase().contains("r")) {
					invoicetype = "regular";
					interfaceCode = "T109";
				} else if (linecontent[44].toLowerCase().contains("n")) {
					invoicetype = "credit";
					interfaceCode = "T110";
				} else if (linecontent[44].toLowerCase().contains("d")) {
//                    invoicetype = "debit";    //changed as per dhl requirement to stop all debit notes and treat them as credit notes.
					invoicetype = "regular";
					interfaceCode = "T109";
				} else if (linecontent[44].toLowerCase().contains("c")) {
					invoicetype = "cash";
					interfaceCode = "T109";
					if ("".equals(tinno)) {
						tinno = CompanyTinNo;
						Tablecontent.put("tx_pyr_reg_cd", tinno);
						Tingiven = true;
					}
				}
				if (linecontent[53].toLowerCase().contains("ias")) {
					invoicetype = "duty";
					interfaceCode = "T109";

					if ("".equals(tinno) && (linecontent[2].toLowerCase().contains("dutyugebb")
							|| linecontent[2].toLowerCase().contains("dutyugdtp")
							|| linecontent[2].toLowerCase().contains("dutyugcash"))) {
						tinno = CompanyTinNo;
						Tablecontent.put("tx_pyr_reg_cd", tinno);
						Tingiven = true;
					}
				}
				if (linecontent[52].contains(".02")) {
					Tablecontent.put("individualTaxType", "ucclevy");
					taxtype = gettaxtype("ucclevy");
				} else if (linecontent[52].contains(".18")) {
					Tablecontent.put("individualTaxType", "vat");
					taxtype = gettaxtype("vat");
				} else if (linecontent[52].contains(".20")) {
					Tablecontent.put("individualTaxType", "ucc+vat");
					taxtype = gettaxtype("ucc+vat");
				} else if (linecontent[52].contains(".00") && tax <= 0.0) {
					Tablecontent.put("individualTaxType", "vatzero");
					taxtype = gettaxtype("vatzero");
				} else if (linecontent[52].contains(".00") && tax > 0.0) {
					Tablecontent.put("individualTaxType", "ucc+vat");
					taxtype = gettaxtype("ucc+vat");
				} else {
					Tablecontent.put("taxtype", "");
				}

				if (linecontent[2].contains("329024088") || linecontent[2].contains("329026691")) {
					foreigner = "true";
					tinno = CompanyTinNo;
					Tablecontent.put("tx_pyr_reg_cd", tinno);
					Tablecontent.replace("tx_pyr_reg_cd", tinno);
					Tablecontent.put("foreigner", foreigner);
					Tingiven = true;
				}
				Tablecontent.put("invoicetype", invoicetype);
				Tablecontent.put("foreigner", foreigner);
				tableRows.add(Tablecontent);
			}
			Invoicecontent.put("TableContent", tableRows);
			Invoicecontent.put("invoicetype", invoicetype);
			Invoicecontent.put("taxtype", taxtype);
			Invoicecontent.put("interfaceCode", interfaceCode);
			Invoicecontent.put("Tingiven", Tingiven);
		} catch (IOException e) {
			System.out.println(e);
			e.printStackTrace();
		} finally {
			if (reader != null) {
				reader.close();
			}
		}
		return Invoicecontent;
	}

	public String gettaxtype(String taxtypesent) {
		String invoicetaxtype = taxtype;
		if ("".equals(invoicetaxtype)) {
			invoicetaxtype = taxtypesent;
		} else {
			switch (taxtypesent) {
			case "ucclevy":
				if (null != invoicetaxtype) {
					switch (invoicetaxtype) {
					case "ucclevy":
						invoicetaxtype = "ucclevy";
						break;
					case "vat":
						invoicetaxtype = "ucc+vat";
						break;
					case "vatzero":
						invoicetaxtype = "ucclevy+vatzero";
						break;
					case "ucc+vat":
						invoicetaxtype = "ucc+vat";
						break;
					default:
						break;
					}
				}
				break;
			case "vat":
				if (null != invoicetaxtype) {
					switch (invoicetaxtype) {
					case "vat":
						invoicetaxtype = "vat";
						break;
					case "vatzero":
						invoicetaxtype = "vatzero+vat";
						break;
					case "ucc+vat":
						invoicetaxtype = "ucc+vat";
						break;
					case "ucclevy":
						invoicetaxtype = "ucc+vat";
						break;
					default:
						break;
					}
				}
				break;
			case "ucc+vat":
				if (null != invoicetaxtype) {
					switch (invoicetaxtype) {
					case "vatzero":
						invoicetaxtype = "ucc+vat+vatzero";
						break;
					case "ucc+vat":
						invoicetaxtype = "ucc+vat";
						break;
					default:
						invoicetaxtype = "ucc+vat";
						break;
					}
				}
				break;
			case "vatzero":
				if (null != invoicetaxtype) {
					switch (invoicetaxtype) {
					case "vatzero":
						invoicetaxtype = "vatzero";
						break;
					case "vat":
						invoicetaxtype = "vatzero+vat";
						break;
					case "ucc+vat":
						invoicetaxtype = "ucc+vat+vatzero";
						break;
					case "ucclevy":
						invoicetaxtype = "ucclevy+vatzero";
						break;
					default:
						break;
					}
				}
				break;
			case "ucclevy+vatzero":
				invoicetaxtype = "ucclevy+vatzero";
				break;
			}
		}
		return invoicetaxtype;
	}
}
