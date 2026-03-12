package org.mrkf.dp.utils;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class DPLogger {

	private static Logger logger = Logger.getLogger(Package.getPackages()[0].getName());
	
	private static String logFileName = null;
	
	public static void init(String env) {
		// TODO Auto-generated method stub
		FileHandler fh;
		try {
			logFileName = "testing_" + env + System.currentTimeMillis();
			fh = new FileHandler(logFileName);
			logger.addHandler(fh);
			SimpleFormatter formatter = new SimpleFormatter();
			fh.setFormatter(formatter);
		} catch (SecurityException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public static void logStartTest(String functionality) {
		logger.logp(Level.INFO, DPLogger.class.getName(), DPLogger.class.getMethods()[0].getName(), "====STARTED TEST REPORT FOR " + functionality + " ====");
	}
	
	public static void logEndTest(String functionality) {
		logger.logp(Level.INFO, DPLogger.class.getName(), DPLogger.class.getMethods()[0].getName(), "====END TEST REPORT FOR " + functionality + " ====");
	}
	
	public static void logInfo(String message, String clazz, String method) {
		if (clazz.contains("AppSyncServiceErrorHandler") || clazz.contains("AppSyncServiceResponseHandler"))
			message = buildResponse(message);
		else
			message = buildRequest(message);
		logger.logp(Level.INFO, clazz, method, message);
	}
	
	private static String buildRequest(String message) {
		// TODO Auto-generated method stub
		message = "Request: " + message;
		return message;
	}

	private static String buildResponse(String message) {
		// TODO Auto-generated method stub
		message = "Response: " + message;
		return message;
	}

	public static void logError(String message, String clazz, String method) {
		message = buildError(message);	
		logger.logp(Level.SEVERE, clazz, method, message);
	}

	private static String buildError(String message) {
		// TODO Auto-generated method stub
		message = "Response Error: " + message;
		return message;
	}
	
	public static String getLogFileName() {
		return logFileName;
	}
	
}