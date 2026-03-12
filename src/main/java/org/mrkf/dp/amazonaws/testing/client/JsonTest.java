package org.mrkf.dp.amazonaws.testing.client;

import org.json.JSONObject;

public class JsonTest {

	public static void main(String r[]) {
		String s = "{\"k\": \"v\"}";
		JSONObject o = new JSONObject(s);
//		System.out.println(o.get("a").getClass());
		System.out.println(o.isNull("a"));
	}
	
}
