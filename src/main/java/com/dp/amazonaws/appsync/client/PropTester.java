package com.dp.amazonaws.appsync.client;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class PropTester {

	public static void main(String ap[]) throws IOException {
		//CachingHandler.initHandler("dev");
		CachingHandler.put("key1", "val11", "sdfsadfafsComments");
		CachingHandler.put("key2", "val12", null);
		CachingHandler.put("key3", "val13", "Some comment");
		System.out.println(CachingHandler.get("key2"));
		
	}

}
