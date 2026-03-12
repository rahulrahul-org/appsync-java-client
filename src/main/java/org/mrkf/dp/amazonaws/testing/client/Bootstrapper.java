package org.mrkf.dp.amazonaws.testing.client;


import org.mrkf.dp.utils.CachingHandler;
import org.mrkf.dp.utils.DPLogger;

public class Bootstrapper {

	private String env;
	
	TestingMenu menu = new TestingMenu();

	public Bootstrapper(String env) {
		System.out.println("Bootstrapping with env: " + env);

		if (!env.equalsIgnoreCase("dev") && !env.equalsIgnoreCase("test") && !env.equalsIgnoreCase("prod")) {
			System.err.println("Please put the program parameter as: test OR dev OR prod");
			System.exit(1);
		}

		this.env = env;
		DPLogger.init(env);
	}


	protected void bootstrap() throws Exception {
		CachingHandler handler = CachingHandler.initHandler(env);
		int option = 0;
		while (true) {
			if (env.equalsIgnoreCase("prod"))
				menu.createProdMenu();
			if (env.equalsIgnoreCase("dev") || env.equalsIgnoreCase("test"))
				menu.createNonProdMenu(env);
			
			option = menu.promptUser();
			TestExecutor executor = new TestExecutor(env, handler.getCdnEndPoint(), handler.getApiEndPoint());
			executor.startExecution(env, option);
			if (isValidEnv())
				continue;
			else
				System.out.println("Please configure your env as dev/test/prod. Currently its: " + env);
		}
	}

	private boolean isValidEnv() {
		// TODO Auto-generated method stub
		if (env.equalsIgnoreCase("prod") || env.equalsIgnoreCase("test") || env.equalsIgnoreCase("dev"))
			return true;
		else
			return false;
	}

}
