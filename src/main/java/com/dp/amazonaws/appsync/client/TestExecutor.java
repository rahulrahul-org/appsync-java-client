package com.dp.amazonaws.appsync.client;

import java.io.IOException;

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
			testClient.testGetComments();
			break;
		case 7:
			testClient.testAddPost();
			break;
		case 8:
			testClient.testPostComment("Test Comment");
			break;
		case 9:
			testClient.testMakeFavorite();
			break;
		case 10:
			testClient.testRemoveFavorite();
			break;
		case 13:
			testClient.testCloseAccount();
			break;
		default:
			System.out.println("");
		}
	}

	private void executeProdTestCases(int option) throws Exception {
		// TODO Auto-generated method stub
		throw new Exception("Not implemented yet!");
	}

}
