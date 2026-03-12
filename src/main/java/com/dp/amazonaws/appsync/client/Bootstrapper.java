package com.dp.amazonaws.appsync.client;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Bootstrapper {

	private String env;

	private Logger logger;

	public Bootstrapper(String env) {
		System.out.println("Bootstrapping with env: " + env);
		
		if (!env.equalsIgnoreCase("dev") && !env.equalsIgnoreCase("test") && !env.equalsIgnoreCase("prod")) {
			System.err.println("Please put the program parameter as: test OR dev OR prod");
			System.exit(1);
		}

		this.env = env;
		this.logger = Logger.getLogger("DPTestingLogger_" + env);
	}

	private Logger getLogger() {
		FileHandler fh;
		try {
			fh = new FileHandler("testing_" + env + System.currentTimeMillis());
			logger.addHandler(fh);
			SimpleFormatter formatter = new SimpleFormatter();
			fh.setFormatter(formatter);
		} catch (SecurityException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return logger;
	}

	protected void bootstrap() throws Exception {
		this.logger = getLogger();
		CachingHandler handler = CachingHandler.initHandler(env);
		int option = 0;
		if (env.equalsIgnoreCase("prod")) {
			TestingMenu.createProdMenu();
			option = TestingMenu.getInputForProd();
		}
		if (!env.equalsIgnoreCase("dev") || !env.equalsIgnoreCase("test")) {
			TestingMenu.createNonProdMenu(env);
			option = TestingMenu.getInputForNonProd();
		}
		TestExecutor executor = new TestExecutor(env, handler.getCdnEndPoint(), handler.getApiEndPoint());
		executor.startExecution(env, option);
	}

}
