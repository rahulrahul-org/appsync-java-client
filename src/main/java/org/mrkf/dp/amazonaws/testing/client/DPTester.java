/**
 * java -cp dp-1.0.0.jar --add-opens java.base/java.lang=ALL-UNNAMED org.mrkf.dp.amazonaws.testing.client.DPTester dev
 */
package org.mrkf.dp.amazonaws.testing.client;

public class DPTester {

	public static void main(String args[]) throws Exception {
		DPTester tester = new DPTester();
		if (!tester.isAWSEnvSetup()) {
			System.err.println("Error!! Please setup environment variable with AWS credentials/profile.");
			return;
		}
		String env = args[0];
		tester.bootstrap(env);
	}
	
	private void bootstrap(String env) throws Exception {
		// TODO Auto-generated method stub
		Bootstrapper bootstrapper = new Bootstrapper(env);
		bootstrapper.bootstrap();
	}

	private boolean isAWSEnvSetup() {
		if (System.getenv("AWS_SECRET_ACCESS_KEY") == null || System.getenv("AWS_ACCESS_KEY_ID") == null)
			return false;
		else
			return true;
	}
}