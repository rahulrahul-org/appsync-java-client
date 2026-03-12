package org.mrkf.dp.amazonaws.appsync.client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;
import org.mrkf.dp.amazonaws.appsync.schema.APIRequest;
import org.mrkf.dp.utils.CachingHandler;

public class Queries {

	private static JSONObject getMyPosts() throws IOException {
		JSONObject myPosts = new JSONObject();
		myPosts.put("deviceId", CachingHandler.get("DEVICE_ID"));
		return myPosts;
	}

	protected static APIRequest convertToMyPostsAPI(String nextToken) throws IOException {
		JSONObject myPostsInput = getMyPosts();
		APIRequest apiRequest = new APIRequest();
		apiRequest.setInput(myPostsInput);
		if (nextToken != null)
			apiRequest.setNextToken(nextToken);
		apiRequest.setLimit(2);
		apiRequest.setApiName("getMyPosts");
		apiRequest.setQueryType("query");
		List results = new ArrayList();
		results.add("items");
		List post = new ArrayList();
		post.add("resizedKeys");
		post.add("description");
		post.add("location");
		post.add("createdOn");
		post.add("id");
		results.add(post);
		results.add("nextToken");
		apiRequest.setOutput(results);

//		StringBuffer buff = new StringBuffer();
//		buff.append("query GetMyPostsQuery { getMyPosts(input: ");
//		buff.append(myPostsInput);
//		buff.append("){ items { resizedKeys description location createdOn id } nextToken}}");
		return apiRequest;
	}

	private static JSONObject getSearchPostsByLocation(String location, String item) throws Exception {
		JSONObject searchByLocation = new JSONObject();
		searchByLocation.put("deviceId", CachingHandler.get("DEVICE_ID"));
		if (item != null && !item.isBlank())
			searchByLocation.put("item", item);
		if (location == null || location.isBlank())
			throw new Exception("Location cannot be null! Put the location as <Suburb>, <State>, <Zip>");
		searchByLocation.put("location", location);
		return searchByLocation;
	}

	protected static APIRequest convertToSearchPostsByLocationsAPI(String location, String item, String nextToken) throws Exception {
		JSONObject input = getSearchPostsByLocation(location, item);
		APIRequest request = new APIRequest();
		request.setApiName("searchPostsByLocation");
		request.setInput(input);
		request.setLimit(2);
		if (nextToken != null)
			request.setNextToken(nextToken);
		request.setQueryType("query");
		List outputs = new ArrayList();
		outputs.add("items");
		List posts = new ArrayList();
		posts.add("id");
		outputs.add(posts);
		outputs.add("nextToken");
		request.setOutput(outputs);
		System.out.println("Final API Request: " + request);
		return request;
	}

	private static JSONObject getPost(String postId) throws JSONException, IOException {
		JSONObject post = new JSONObject();
		post.put("deviceId", CachingHandler.get("DEVICE_ID"));
		if (postId != null)
			post.put("id", postId);
		return post;
	}

	protected static APIRequest convertToGetPostAPI(String postId) throws JSONException, IOException {
		JSONObject input = getPost(postId);
		APIRequest request = new APIRequest();
		request.setApiName("getPost");
		request.setInput(input);
		request.setQueryType("query");
		List outputs = new ArrayList();
		outputs.add("id");
		outputs.add("location");
		outputs.add("description");
		outputs.add("createdOn");
		request.setOutput(outputs);
		return request;
	}

	protected static APIRequest convertToSuggestSearchableLocationsAPI(
			String location) {
		APIRequest request = new APIRequest();
		request.setApiName("suggestSearchableLocations");
		Map<String, String> inputs = new HashMap<String, String>();
		inputs.put("location", location);
		request.setAttributesInput(inputs);
		request.setQueryType("query");
		List outputs = new ArrayList();
		outputs.add("items");
		request.setOutput(outputs);
		return request;
	}

	protected static APIRequest convertToSuggestSearchableItemsAPI(String characters) {
		// TODO Auto-generated method stub
		APIRequest request = new APIRequest();
		request.setApiName("suggestSearchableItems");
		Map<String, String> inputs = new HashMap<String, String>();
		inputs.put("description", characters);
		request.setAttributesInput(inputs);
		request.setQueryType("query");
		List outputs = new ArrayList();
		outputs.add("items");
		List posts = new ArrayList();
		posts.add("id");
		posts.add("description");
		outputs.add(posts);
		request.setOutput(outputs);
		return request;
	}

	private static JSONObject getSearchPostsByCoordinates(float lat, float lon, float radius) throws JSONException, IOException {
		// TODO Auto-generated method stub
		JSONObject searchByCoordinates = new JSONObject();
		searchByCoordinates.put("deviceId", CachingHandler.get("DEVICE_ID"));
		searchByCoordinates.put("latitude", lat);
		searchByCoordinates.put("longitude", lon);
		searchByCoordinates.put("radius", radius);
		return searchByCoordinates;
	}

	protected static APIRequest convertToSearchPostsByCoordinatesAPI(float lat, float lon, float radius, String nextToken) throws JSONException, IOException {
		// TODO Auto-generated method stub
		JSONObject input = getSearchPostsByCoordinates(lat, lon, radius);
		APIRequest request = new APIRequest();
		request.setApiName("searchPostsByCoordinates");
		request.setInput(input);
		if (nextToken != null)
			request.setNextToken(nextToken);
		request.setQueryType("query");
		List outputs = new ArrayList();
		outputs.add("items");
		List posts = new ArrayList();
		posts.add("id");
		outputs.add(posts);
		outputs.add("nextToken");
		request.setOutput(outputs);
		return request;
	}

	private static JSONObject getCommentsForPostInput(String postId) throws JSONException, IOException {
		// TODO Auto-generated method stub
		JSONObject getCommentsForPost = new JSONObject();
		getCommentsForPost.put("deviceId", CachingHandler.get("DEVICE_ID"));
		getCommentsForPost.put("postId", postId);
		return getCommentsForPost;
	}

	protected static APIRequest convertToGetCommentsAPI(String postId, String nextToken) throws JSONException, IOException {
		// TODO Auto-generated method stub
		JSONObject input = getCommentsForPostInput(postId);
		APIRequest request = new APIRequest();
		request.setApiName("getComments");
		request.setInput(input);
		request.setQueryType("query");
		if (nextToken != null)
			request.setNextToken(nextToken);
		List outputs = new ArrayList();
		outputs.add("items");
		List posts = new ArrayList();
		posts.add("id");
		outputs.add(posts);
		outputs.add("nextToken");
		request.setOutput(outputs);
		return request;
	}

	private static JSONObject getMyFavorites() throws JSONException, IOException {
		JSONObject myFavorites = new JSONObject();
		myFavorites.put("deviceId", CachingHandler.get("DEVICE_ID"));

		return myFavorites;
	}

	protected static APIRequest convertToMyFavoritesAPI(String nextToken) throws JSONException, IOException {
		JSONObject input = getMyFavorites();
		APIRequest request = new APIRequest();
		request.setApiName("getMyFavorites");
		request.setInput(input);
		request.setQueryType("query");
		if (nextToken != null)
			request.setNextToken(nextToken);
		List outputs = new ArrayList();
		outputs.add("items");
		List posts = new ArrayList();
		posts.add("id");
		outputs.add(posts);

		outputs.add("nextToken");
		request.setOutput(outputs);
		return request;
	}

	private static JSONObject getCloseAccount() throws JSONException, IOException {
		JSONObject closeAccount = new JSONObject();
		closeAccount.put("deviceId", CachingHandler.get("DEVICE_ID"));

		return closeAccount;		
	}
	
	public static APIRequest convertToCloseAccountAPI() throws JSONException, IOException {
		// TODO Auto-generated method stub
		JSONObject input = getCloseAccount();
		APIRequest request = new APIRequest();
		request.setApiName("closeAccount");
		request.setQueryType("mutation");
		request.setInput(input);
		List outputs = new ArrayList();
		outputs.add("closed");
		request.setOutput(outputs);
		return request;
	}
}