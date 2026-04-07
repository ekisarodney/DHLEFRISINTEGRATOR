package com.dhl.service;

import static com.dhl.config.Constants.FiscalizationEndpoint;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

public class Fiscalize {
	private final String invoicecontent;

	public Fiscalize(String invoicecontent) {
		this.invoicecontent = invoicecontent;
	}

	public Map post_JSON() {
		Map<String, String> decodedResponse = new HashMap<>();
		String decodedString = "";
		String returnCode = "";
		String returnMessage = "";
		String result = "";
		try {
			String query_url = FiscalizationEndpoint;
			String json = invoicecontent;
			URL url = new URL(query_url);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setConnectTimeout(4000);
			conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
			conn.setDoOutput(true);
			conn.setDoInput(true);
			conn.setRequestMethod("POST");

			OutputStream os = conn.getOutputStream();
			os.write(json.getBytes("UTF-8"));
			os.close();

			// read response
			InputStream in = new BufferedInputStream(conn.getInputStream());
			result = org.apache.commons.io.IOUtils.toString(in, "UTF-8");

			JSONObject myResponse = new JSONObject(result);
			// PUT IN TRY CATCH
			JSONObject data = myResponse.getJSONObject("data");
			JSONObject returnStateInfo = myResponse.getJSONObject("returnStateInfo");
			returnCode = returnStateInfo.getString("returnCode");
			returnMessage = returnStateInfo.getString("returnMessage");

			String ZipCode = data.getJSONObject("dataDescription").getString("zipCode");
			byte[] decodedBytes = Base64.getDecoder().decode(data.getString("content"));
			if ("1".equals(ZipCode)) {
				GZIPInputStream zi = null;
				try {
					zi = new GZIPInputStream(new ByteArrayInputStream(decodedBytes));
					decodedString = IOUtils.toString(zi);
				} finally {
					IOUtils.closeQuietly(zi);
				}
//            decodedString = new String(output);
			} else {
				decodedString = new String(decodedBytes);
			}
//        JSONObject DATE = new JSONObject(decodedString);
//        System.out.println(DATE.getString("currentTime"));
			in.close();
			conn.disconnect();
		} catch (Exception e) {
			e.printStackTrace();
//            decodedString = "Error: " + e;
			decodedResponse.put("jsonrequest", invoicecontent);
			decodedResponse.put("jsonresponse", result);
			decodedResponse.put("decodedString", "An Internal Error Occured. Contact Systems Designer");
			decodedResponse.put("returnCode", "xx");
			decodedResponse.put("returnMessage", e.toString());
			return decodedResponse;
		}
		decodedResponse.put("jsonrequest", invoicecontent);
		decodedResponse.put("jsonresponse", result);
		decodedResponse.put("decodedString", decodedString);
		decodedResponse.put("returnCode", returnCode);
		decodedResponse.put("returnMessage", returnMessage);
		return decodedResponse;
	}
}
