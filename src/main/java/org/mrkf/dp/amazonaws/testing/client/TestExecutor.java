package org.mrkf.dp.amazonaws.testing.client;

import java.io.IOException;

import org.mrkf.dp.amazonaws.appsync.client.DPAppSyncClient;
import org.mrkf.dp.amazonaws.testing.client.DPTestCases.MenuMethodMap;
import org.mrkf.dp.utils.CachingHandler;
import org.mrkf.dp.utils.DPLogger;
import org.mrkf.dp.utils.DPStub;


public class TestExecutor {

	DPAppSyncClient testClient = null;
	

	public TestExecutor(String env, String cdnEndpoint, String apiEndpoint) throws Exception {
		testClient = new DPAppSyncClient(apiEndpoint, cdnEndpoint, env);
	}

	public void startExecution(String env, int option) throws IOException, Exception {
		// TODO Auto-generated method stub
		
		if (env.equalsIgnoreCase("prod")) {
			executeProdTestCases(option);
		} else {
			executeNonProdTestCases(env, option);
		}
	}

	private void executeNonProdTestCases(String env, int option) throws IOException, Exception {
		// TODO Auto-generated method stub
		
		switch (option) {
		case 1:
			testClient.testGetMyPost();
			break;
		case 2:
			testClient.testGetMyFavorites();
			break;
		case 3:
			testClient.testGetPost();
			break;
		case 4:
			String location = DPStub.getLocation();
			String item = DPStub.getItem();
			testClient.testSearchPostsByLocation(location, null);
			break;
		case 5:
			float lat = DPStub.getLongitude();
			float lon = DPStub.getLatitude();
			float radius = DPStub.getRadius();
		
			testClient.testSearchPostsByCoordinates(lat, lon, radius);
			break;
		case 6:
			testClient.testSuggestSearchableLocation(DPStub.getLocationFromUser());
			break;
		case 7:
			testClient.testSuggestSearchableItems(DPStub.getItemFromUser());
			break;
		case 8:
			testClient.testGetComments();
			break;
		case 9:
			testClient.testAddPost();
			break;
		case 10:
			testClient.testPostComment(DPStub.getComment());
			break;
		case 11:
			testClient.testMakeFavorite();
			break;
		case 12:
			testClient.testRemoveFavorite();
			break;
		case 13:
			testClient.testSharePost();
			break;
		case 14: 
			testClient.testCloseAccount();
			System.exit(0);
		case 15:
			System.out.println("Thanks for using the test client. Your testing logs for this session is available in the file: " + DPLogger.getLogFileName());
			System.exit(0);
		}
	}

	private void executeProdTestCases(int option) throws Exception {
		// TODO Auto-generated method stub
		throw new Exception("Not implemented yet!");
	}

}
