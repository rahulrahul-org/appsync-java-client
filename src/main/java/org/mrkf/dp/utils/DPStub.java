package org.mrkf.dp.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.Random;

public class DPStub {

	private static String getResponse(String prompt) throws IOException {
		System.out.print(prompt);
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		return br.readLine();
	}

	public static String getLocation() {
		// TODO Auto-generated method stub
		return "Ringwood, VIC, 3134";
	}

	public static String getItem() {
		// TODO Auto-generated method stub
		String randomItem = (new Random().nextInt() < 0) ? "chair" : null;
		return randomItem;
	}

	public static float getLongitude() throws IOException {
		// TODO Auto-generated method stub
		String lonPrompt = "Enter latitude between 113.6594 and 153.61194: ";
		String lonS = getResponse(lonPrompt);
		float lon = Float.valueOf(lonS);
		while (lon > 153.61194 || lon < 113.6594) {
			lonS = getResponse(lonPrompt);
			lon = Float.valueOf(lonS);
		}
		return lon;
	}

	public static float getLatitude() throws IOException {
		// TODO Auto-generated method stub
		String latPrompt = "Enter latitude between -43.00311 and -12.46113: ";
		String latS = getResponse(latPrompt);
		float lat = Float.valueOf(latS);
		while (lat > -12.46113 || lat < -43.00311) {
			latS = getResponse(latPrompt);
			lat = Float.valueOf(latS);
		}
		return lat;
	}

	public static float getRadius() throws IOException {
		// TODO Auto-generated method stub
		String radPrompt = "Enter search radius between 1 and 10000: ";
		String rads = getResponse(radPrompt);
		float r = Float.valueOf(rads);
		while (r > 10000 || r < 1) {
			rads = getResponse(radPrompt);
			r = Float.valueOf(rads);
		}
		return r;
	}

	public static String getLocationFromUser() throws IOException {
		// TODO Auto-generated method stub
		String locationPrompt = "Enter search Location: ";
		String locn = getResponse(locationPrompt);

		while (locn.isEmpty() || locn.length() < 2) {
			locn = getResponse("Please enter at least 2 characters: ");
		}
		return locn;
	}

	public static String getItemFromUser() throws IOException {
		// TODO Auto-generated method stub
		String itemPrompt = "Enter search item: ";
		String item = getResponse(itemPrompt);

		while (item.isEmpty() || item.length() < 2) {
			item = getResponse("Please enter at least 2 characters: ");
		}
		return item;
	}

	public static String getComment() throws IOException {
		String comment = null;
		String commentPrompt = "Enter Comment: ";
		comment = getResponse(commentPrompt);

		if (comment.isEmpty()) {
			System.out.println("Comment is Empty. Generating random text...");
			byte[] array = new byte[50]; // length is bounded by 50
			new Random().nextBytes(array);
			comment = new String(array, Charset.forName("UTF-8"));
		}

		return comment;
	}

}