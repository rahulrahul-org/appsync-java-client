package com.dp.amazonaws.appsync.client;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

public class FileTest {

	public static void main(String args[]) throws IOException, ParseException {
		File file = new File("test");
		FileInputStream fis = null;
		FileOutputStream fos = null;
		if (!file.exists())
			file.createNewFile();
		fis = new FileInputStream(file);
		Properties props = new Properties();
		
		fis = new FileInputStream(file);
		BufferedReader br = new BufferedReader(new InputStreamReader(fis));
		String commentLing = br.readLine();
		if (commentLing.startsWith("#")) {
			commentLing = commentLing.substring(1);
			SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy");
			
			Date d = sdf.parse(commentLing);
			Date current = new Date();
			long secs = (current.getTime() - d.getTime()) / 1000;
			int hours = (int) (secs / 3600);    
			secs = secs % 3600;
			int mins = (int) (secs / 60);
			secs = secs % 60;
			System.out.println("Hours: " + hours);
			System.out.println("Minutes: " + mins);
			System.out.println("Seconds: " + secs);
		}
		props.load(fis);
		props.put("key", "value");
		fos = new FileOutputStream(file);
		props.store(fos, null);
		fis.close();
		fos.close();
	}

}
