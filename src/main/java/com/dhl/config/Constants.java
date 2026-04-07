package com.dhl.config;

import java.util.ArrayList;
import java.util.HashMap;

public class Constants {
	public static final String FiscalizationEndpoint = "http://127.0.0.1:9880/efristcs/ws/tcsapp/getInformation";
	public static final String SystemPathtoInstallation = "C:/Users/Public/dhlefirs";
	public static final String CompanydataExchangeId = "9230489223014123";
	public static final String CompanydeviceMAC = "C8-D9-D2-2F-24-57";
	public static final String CompanydeviceNo = "TCS5c68e6285421804";
	public static final String CompanyTinNo = "1000028656";
	public static final String CompanylegalName = "DHL INTERNATIONAL (U) LTD";
	public static final String CompanybusinessName = "DHL INTERNATIONAL (U) LTD";
	public static final String Companyaddress = "Kampala";
	public static final String CompanymobilePhone = "2560778497936";
	public static final String CompanylinePhone = "2560778497936";
	public static final String CompanyemailAddress = "support@dhl.com";
	public static final String CompanyplaceOfBusiness = "54 UPPER KOLOLO TERRACE DHL HOUSE KAMPALA KAMPALA KAMPALA CENTRAL DIVI KAMPALA CENTRAL DIVISION KOLOLO IV";
	public static final String CompanygoodsCategoryId = "78101504";
	public static final String CompanygoodsCategoryName = "Air transport of letters and parcels";
	public static final String Companyitem = "Parcel Shipment";
	public static final String CompanyunitOfMeasure = "PC";
	public static final String CompanyfileType = "txt";
	public static final String CompanyfileTypeFilter = "*.txt";
	public static final String CompanyfileTypeFilterRegex = ".+[.]TXT$|.+[.]txt$";
	public static String ClientAddress = "";
	public static String ClientLegalName = "";
	public static ArrayList<HashMap<String, String>> linenumberidentifierandlinenumberstore = new ArrayList<>();
	public static ArrayList<HashMap<String, String>> airwaybillandlinenumberstore = new ArrayList<>();
}
