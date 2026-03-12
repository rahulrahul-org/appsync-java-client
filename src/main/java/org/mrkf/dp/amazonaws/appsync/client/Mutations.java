package org.mrkf.dp.amazonaws.appsync.client;

import java.util.List;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Date;
import java.util.Random;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.mrkf.dp.amazonaws.appsync.schema.APIRequest;
import org.mrkf.dp.utils.CachingHandler;

import com.amazonaws.util.DateUtils;
import com.fasterxml.jackson.core.JsonParser;

public class Mutations {

	private static JSONObject readJsonFile() throws IOException {
		BufferedReader reader = new BufferedReader(new InputStreamReader(Mutations.class.getClassLoader().getResourceAsStream("posts.json")));
		StringBuffer buff = new StringBuffer();
		String line = reader.readLine();
		while (line != null) {
			buff.append(line);
			line = reader.readLine();
		}
		JSONObject jsonObj = new JSONObject(buff.toString());
		return jsonObj;
	}

	public static String ADD_USER_V2 = "mutation MyMutation {\r\n" + "  addUser(input: {}){\r\n" + "    id\r\n"
			+ "    createdOn\r\n" + "  }\r\n" + "}";

	public static String ADD_USER_V1 = "mutation MyMutation {\r\n" + "  addUser(input: {deviceId: dummy}){\r\n"
			+ "    id\r\n" + "    createdOn\r\n" + "  }\r\n" + "}";

	protected static String getAddPost() throws IOException {
		JSONObject j = readJsonFile();
		JSONArray posts = j.getJSONArray("posts");
		int size = posts.length();
		int index = (int) (Math.random() * size);
		JSONObject post = (JSONObject) posts.get(index);
		post.put("deviceId", CachingHandler.get("DEVICE_ID"));
		String postDate = DateUtils.formatISO8601Date(new Date());
		post.put("postTimestamp", postDate);
		String postInput = post.toString();
		return postInput;
	}

	protected static JSONObject getMakeFavorite(String postId, String description, String location, String createdOn)
			throws Exception {
		JSONObject makeFavInput = new JSONObject();
		makeFavInput.put("deviceId", CachingHandler.get("DEVICE_ID"));
		makeFavInput.put("createdOn", createdOn);
		makeFavInput.put("location", location);
		makeFavInput.put("description", description);
		makeFavInput.put("postId", postId);
		return makeFavInput;
	}

	protected static APIRequest convertToAddPostAPI(String postInput) {
		JSONObject post = new JSONObject(postInput);
//		postInput = postInput.replaceAll("\\\"(\\w+)\\\"\\:", "$1:");
		StringBuffer buff = new StringBuffer();
		APIRequest request = new APIRequest();
		request.setApiName("addPost");
		request.setQueryType("mutation");
		request.setInput(post);
		List outputs = new ArrayList();
		outputs.add("id");
		request.setOutput(outputs);
		return request;
	}

	public static String getAddUserV2(String deviceId) {
		JSONObject jsonObj = new JSONObject();
		jsonObj.put("deviceId", deviceId);
		String addUserInput = jsonObj.toString();
		addUserInput = addUserInput.replaceAll("\\\"(\\w+)\\\"\\:", "$1:");
		StringBuffer buff = new StringBuffer();
		buff.append("mutation addUser { addUser(input: ");
		buff.append(addUserInput);
		buff.append("){ id createdOn }}");
		return buff.toString();
	}

	public static APIRequest convertToMakeFavoriteAPI(String postId, String description, String location,
			String createdOn) throws Exception {
		// TODO Auto-generated method stub
		JSONObject fav = getMakeFavorite(postId, description, location, createdOn);
		APIRequest request = new APIRequest();
		request.setApiName("makeFavorite");
		request.setQueryType("mutation");
		request.setInput(fav);
		List outputs = new ArrayList();
		outputs.add("id");
		request.setOutput(outputs);
		return request;
	}
	
	public static APIRequest convertToRemoveFavoriteAPI(String postId) throws JSONException, IOException {
		JSONObject removeFavInput = new JSONObject();
		removeFavInput.put("deviceId", CachingHandler.get("DEVICE_ID"));
		removeFavInput.put("postId", postId);
		APIRequest request = new APIRequest();
		request.setApiName("removeFavorite");
		request.setQueryType("mutation");
		request.setInput(removeFavInput);
		List outputs = new ArrayList();
		outputs.add("id");
		request.setOutput(outputs);
		return request;		
	}

	public static APIRequest convertToAddCommentAPI(String postId, String comment) throws JSONException, IOException {
		// TODO Auto-generated method stub
		JSONObject addCommentInput = new JSONObject();
		addCommentInput.put("deviceId", CachingHandler.get("DEVICE_ID"));
		addCommentInput.put("postId", postId);
		String commentDate = DateUtils.formatISO8601Date(new Date());
		addCommentInput.put("commentTimestamp", commentDate);
		addCommentInput.put("comment", comment);
		APIRequest request = new APIRequest();
		request.setApiName("addComment");
		request.setQueryType("mutation");
		
		request.setInput(addCommentInput);
		List outputs = new ArrayList();
		outputs.add("id");
		outputs.add("comment");
		request.setOutput(outputs);
		return request;
	}

	public static APIRequest convertToAddSharePostAPI(String postId) throws JSONException, IOException {
		// TODO Auto-generated method stub
		JSONObject addShareInput = new JSONObject();
		addShareInput.put("deviceId", CachingHandler.get("DEVICE_ID"));
		addShareInput.put("postId", postId);
		String shareDate = DateUtils.formatISO8601Date(new Date());
		addShareInput.put("shareTimestamp", shareDate);
		APIRequest request = new APIRequest();
		request.setApiName("addSharePost");
		request.setQueryType("mutation");
		
		request.setInput(addShareInput);
		List outputs = new ArrayList();
		outputs.add("id");
		outputs.add("postId");
		request.setOutput(outputs);
		return request;
	}
}
