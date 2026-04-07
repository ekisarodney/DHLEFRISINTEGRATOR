package com.dhl.service;

import static com.dhl.config.Constants.CompanyTinNo;
import static com.dhl.config.Constants.CompanydataExchangeId;
import static com.dhl.config.Constants.CompanydeviceMAC;
import static com.dhl.config.Constants.CompanydeviceNo;

import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;

public class InterfaceCodesRequests {

	private final String interfaceCode;
	private final String contentjson;
	SimpleDateFormat datetimefmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	public InterfaceCodesRequests(String interfaceCode, String contentjson) {
		this.interfaceCode = interfaceCode;
		this.contentjson = contentjson;
	}

	public String returnjsonforinterfacecode() {
		String requestbody = "";
		String dataExchangeId = CompanydataExchangeId;
		String deviceMAC = CompanydeviceMAC;
		String deviceNo = CompanydeviceNo;
		String TinNo = CompanyTinNo;
		String codeType = "0";
		String encryptCode = "0";
		String requestTime = datetimefmt.format(new Date());
		Base64.Encoder encoder = Base64.getEncoder();
		String encodedString = "";
		String interfaceCodetouse = "T101";

		switch (interfaceCode.toLowerCase()) {
		case "t101": //Get Server Time
			encodedString = "";
			codeType = "0";
			encryptCode = "0";
			interfaceCodetouse = "T101";
			break;
		case "t103": //Get Server Time
			encodedString = "";
			codeType = "0";
			encryptCode = "0";
			interfaceCodetouse = "T103";
			break;
		case "t109": //Invoice Upload
			encodedString = encoder.encodeToString(contentjson.getBytes());
			codeType = "1";
			encryptCode = "1";
			interfaceCodetouse = "T109";
			break;
		case "t108": //Invoice Details
			encodedString = encoder.encodeToString(contentjson.getBytes());
			codeType = "1";
			encryptCode = "1";
			interfaceCodetouse = "T108";
			break;
		case "t110": //credit note application
			encodedString = encoder.encodeToString(contentjson.getBytes());
			codeType = "1";
			encryptCode = "1";
			interfaceCodetouse = "T110";
			break;
		case "t111": //cancel credit note
			encodedString = encoder.encodeToString(contentjson.getBytes());
			codeType = "1";
			encryptCode = "1";
			interfaceCodetouse = "T111";
			break;
		case "t119": //query tax payer information by tin
			encodedString = encoder.encodeToString(contentjson.getBytes());
			codeType = "1";
			encryptCode = "1";
			interfaceCodetouse = "T119";
			break;
		case "t144": //query tax payer information by tin
			encodedString = encoder.encodeToString(contentjson.getBytes());
			codeType = "1";
			encryptCode = "1";
			interfaceCodetouse = "T144";
			break;
        case "t121":
            encodedString = encoder.encodeToString(contentjson.getBytes());
			codeType = "1";
            encryptCode = "1";
            interfaceCodetouse = "T121";
            break;
		default:
			break;
		}
		requestbody = "{" + "\"data\": {" + "\"content\": \"" + encodedString + "\"," + "\"signature\": \"\","
				+ "\"dataDescription\": {" + "\"codeType\": \"" + codeType + "\"," + "\"encryptCode\": \"" + encryptCode + "\","
				+ "\"zipCode\": \"0\"" + "}" + "}," + "\"globalInfo\": {" + "\"appId\": \"AP04\"," + "\"brn\": \"\","
				+ "\"dataExchangeId\": \"" + dataExchangeId + "\"," + "\"deviceMAC\": \"" + deviceMAC + "\","
				+ "\"deviceNo\": \"" + deviceNo + "\"," + "\"extendField\": {}," + "\"longitude\": \"0\","
				+ "\"latitude\": \"0\"," + "\"interfaceCode\": \"" + interfaceCodetouse + "\","
				+ "\"requestCode\": \"TP\"," + "\"requestTime\": \"" + requestTime + "\"," + "\"responseCode\": \"TA\","
				+ "\"taxpayerID\": \"1\"," + "\"tin\": \"" + TinNo + "\"," + "\"userName\": \"admin\","
				+ "\"version\": \"1.1.20191201\"" + "}," + "\"returnStateInfo\": {" + "\"returnCode\": \"\","
				+ "\"returnMessage\": \"\"" + "}" + "}";

		return requestbody;
	}
}