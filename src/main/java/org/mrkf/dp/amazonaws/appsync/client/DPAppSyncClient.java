package org.mrkf.dp.amazonaws.appsync.client;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.Set;

import javax.imageio.ImageIO;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.mrkf.dp.amazonaws.appsync.auth.AppSyncCognitoOTPAuth;
import org.mrkf.dp.amazonaws.appsync.utils.AppSyncUtils;
import org.mrkf.dp.utils.CachingHandler;
import org.mrkf.dp.utils.DPLogger;

public class DPAppSyncClient {

	private List listOfPosts = null;
	private String cdnURL = null;
	private String apiURL = null;

	AppSyncUtils helper = null;

	private AppSyncCognitoOTPAuth appsyncAuth = null;

	private static Properties props = new Properties();

	private DPAppSyncClient() {

	}

	private List getListOfPostsToChooseFrom() {
		List randomIds = new ArrayList();
		if (listOfPosts == null || listOfPosts.isEmpty()) {
			System.err.println("List is not initialized");
			return null;
		}
		for (int i = 0; i < 3; ++i) {
			if (listOfPosts.size() < i)
				break;
			else {
				Random r = new Random();
				int index = r.nextInt(listOfPosts.size());
				randomIds.add(listOfPosts.get(index));
			}
		}
		return randomIds;
	}

	public DPAppSyncClient(String apiEndPoint, String cdnEndPoint, String env) throws Exception {
		helper = AppSyncUtils.getAppsyncHelper(env);
		this.apiURL = apiEndPoint;
		this.cdnURL = cdnEndPoint;
	}

	public void testAddUser(String endpoint) throws Exception {
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		String addUserResponse = helper.sendRequest(endpoint, null);
		if (addUserResponse == null)
			throw new NullPointerException();

		JSONObject jsonResponse = new JSONObject(addUserResponse);

		if (jsonResponse == null)
			throw new NullPointerException();
		JSONArray errors = null;
		if (!jsonResponse.isNull("errors")) {
			errors = jsonResponse.getJSONArray("errors");
			if (!errors.isNull(0)) {
				throw new Exception("An error occurred!!");
			}
		}
		Object o = ((JSONObject) jsonResponse.get("data")).get("addUser");
		if (o == null)
			throw new NullPointerException();
		JSONObject addUser = (JSONObject) o;
		String deviceId = addUser.getString("id");
		System.out.println(deviceId);
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	public void testAddPost() throws Exception {
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		String addPostRequest = Mutations.getAddPost();
		JSONObject jsonRequest = new JSONObject(addPostRequest);
		JSONArray mediaKeys = jsonRequest.getJSONArray("mediaKeys");
		String devId = jsonRequest.getString("deviceId");
		JSONArray newMediaKeys = null;
		Set keys = new HashSet();
		for (int index = 0; index < mediaKeys.length(); ++index) {
			String mediaKey = (String) mediaKeys.get(index);

			uploadMedia(mediaKey, this.cdnURL, devId);

			mediaKey = devId + "_" + System.currentTimeMillis();
			keys.add(mediaKey);
			newMediaKeys = new JSONArray(keys);
		}
		jsonRequest.put("mediaKeys", newMediaKeys);
		jsonRequest.put("resizedKeys", newMediaKeys);
		System.out.println("Converted the request to add the post Metadata as: " + jsonRequest.toString());
		String addPostResponse = helper.sendRequest(this.apiURL, Mutations.convertToAddPostAPI(jsonRequest.toString()));
		JSONObject jsonResponse = new JSONObject(addPostResponse);
		if (jsonResponse == null)
			throw new NullPointerException("No JSON Response found");
		JSONObject data = (JSONObject) jsonResponse.get("data");
		if (data == null)
			throw new RuntimeException("No Data Returned");
		Object addPost = ((JSONObject) jsonResponse.get("data")).get("addPost");
		if (addPost == null || addPost.toString().equalsIgnoreCase("null")) {
			JSONArray errors = (JSONArray) jsonResponse.get("errors");
			if (errors != null) {
				JSONObject addPostPath = (JSONObject) errors.get(0);
				String errorMessage = (String) addPostPath.get("message");
				System.out.println("Error: " + errorMessage);
				System.out.println("Complete Error: " + errors.toString());
				return;
			} else {
				System.err.println("No Errors Found!");
			}
			return;
		}
		String postId = ((JSONObject) addPost).getString("id");
		System.out.println(postId);
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	private void uploadMedia(String mediaKey, String cdn, String devId) throws Exception {
		System.out.println("Updated file locations....");

		String currentPath = new java.io.File(".").getCanonicalPath();
		System.out.println("Current dir:" + currentPath);
		System.out.println("Stream: " + getClass().getClassLoader().getResourceAsStream(mediaKey));
		BufferedImage bi = ImageIO.read(getClass().getClassLoader().getResourceAsStream(mediaKey));

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(bi, "jpg", baos);
		byte[] bytes = baos.toByteArray();

		mediaKey = devId + "_" + System.currentTimeMillis();

		this.helper.uploadMediaRequest(bytes, mediaKey, cdn, devId);
	}

	private static JSONObject readJsonFile() throws IOException {
		BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream("posts.json")));
		StringBuffer buff = new StringBuffer();
		String line = reader.readLine();
		while (line != null) {
			buff.append(line);
			line = reader.readLine();
		}
		JSONObject jsonObj = new JSONObject(buff.toString());
		return jsonObj;
	}

	private static void deleteAllPosts(String table) {

	}

	public void testGetMyPost() throws IOException, Exception {
		String nextToken = null;
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		while (true) {
			String myPostsResponse = helper.sendRequest(this.apiURL, Queries.convertToMyPostsAPI(nextToken));
			JSONObject response = new JSONObject(myPostsResponse);
			if (response.has("nextToken")) {
				nextToken = response.getString("nextToken");
				if (nextToken == null || nextToken.equals("null") || nextToken == "null")
					break;
			} else
				break;
		}
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	public void testSearchPostsByLocation(String location, String item) throws Exception {

		if (location == null && item == null)
			throw new NullPointerException("Both location and item cannot be null! ");
		String nextToken = null;
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		while (true) {
			String searchPostsByLocationResponse = helper.sendRequest(this.apiURL,
					Queries.convertToSearchPostsByLocationsAPI(location, item, nextToken));
			JSONObject response = new JSONObject(searchPostsByLocationResponse);
			if (response.has("data")) {
				if (response.getJSONObject("data").has("searchPostsByLocation")) {
					if (response.getJSONObject("data").getJSONObject("searchPostsByLocation").has("nextToken")
							&& !response.getJSONObject("data").getJSONObject("searchPostsByLocation")
									.isNull("nextToken")) {
						nextToken = response.getJSONObject("data").getJSONObject("searchPostsByLocation")
								.getString("nextToken");
						if (nextToken == null || nextToken.equals("null") || nextToken == "null")
							break;
					} else
						break;
				} else
					break;

			} else
				break;
		}
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));

	}

	private List getListOfPostIds(String location, String item) throws Exception {
		List listOfPostIds = new ArrayList();
		// TODO Auto-generated method stub
		if (location == null && item == null)
			throw new NullPointerException("Both location and item cannot be null! ");
		String nextToken = null;
		while (true) {
			String searchPostsByLocationResponse = helper.sendRequest(this.apiURL,
					Queries.convertToSearchPostsByLocationsAPI(location, item, nextToken));
			JSONObject response = new JSONObject(searchPostsByLocationResponse);
			if (response.has("data")) {
				if (response.getJSONObject("data").has("searchPostsByLocation")) {
					if (response.getJSONObject("data").getJSONObject("searchPostsByLocation").has("nextToken")
							&& !response.getJSONObject("data").getJSONObject("searchPostsByLocation")
									.isNull("nextToken")) {
						nextToken = response.getJSONObject("data").getJSONObject("searchPostsByLocation")
								.getString("nextToken");
						JSONArray items = response.getJSONObject("data").getJSONObject("searchPostsByLocation")
								.getJSONArray("items");
						for (Object postItem : items) {
							String postId = ((JSONObject) postItem).getString("id");
							listOfPostIds.add(postId);
						}
						if (nextToken == null || nextToken.equals("null") || nextToken == "null")
							break;
					} else
						break;
				} else
					break;

			} else
				break;
		}
		return listOfPostIds;
	}

	public void testSuggestSearchableLocation(String characters) throws Exception {

		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		String suggestSearchableLocationResponse = helper.sendRequest(this.apiURL,
				Queries.convertToSuggestSearchableLocationsAPI(characters));
		JSONObject response = new JSONObject(suggestSearchableLocationResponse);
		System.out.println(response.toString());

		if (response.has("data")) {
			if (response.getJSONObject("data").has("suggestSearchableLocations")) {
				if (response.getJSONObject("data").getJSONObject("suggestSearchableLocations").has("items") && !response
						.getJSONObject("data").getJSONObject("suggestSearchableLocations").isNull("items")) {
					JSONArray items = response.getJSONObject("data").getJSONObject("suggestSearchableLocations")
							.getJSONArray("items");
					int size = items.length();
					for (int i = 0; i < size; ++i) {
						System.out.println(items.getString(i));
					}
				}
			}
		}
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	public void testSuggestSearchableItems(String characters) throws Exception {
		// TODO Auto-generated method stub

		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		String suggestSearchableLocationResponse = helper.sendRequest(this.apiURL,
				Queries.convertToSuggestSearchableItemsAPI(characters));

		JSONObject response = new JSONObject(suggestSearchableLocationResponse);
		System.out.println(response.toString());

		if (response.has("data")) {
			if (response.getJSONObject("data").has("suggestSearchableItems")) {
				if (response.getJSONObject("data").getJSONObject("suggestSearchableItems").has("items")
						&& !response.getJSONObject("data").getJSONObject("suggestSearchableItems").isNull("items")) {
					JSONArray items = response.getJSONObject("data").getJSONObject("suggestSearchableItems")
							.getJSONArray("items");
					int size = items.length();
					for (int i = 0; i < size; ++i) {
						JSONObject post = items.getJSONObject(i);
						System.out.println(post.getString("id"));
					}
				}
			}
		}
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	private String getPostIdFromUser() throws Exception {
		List ids = getListOfPostsToChooseFrom();
		for (Object post : ids) {
			System.out.println((String) post);
		}
		while (true) {
			System.out.println("Enter one of the post IDs from above: ");
			BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
			String l = br.readLine();
			if (l != null && this.listOfPosts.contains(l))
				return l;
			else {
				System.err.println("Incorrect post ID! Please try again... Enter one of the listed IDs only!");
			}
		}
	}

	private String getPostIdsForLocation() throws Exception {
		List posts = null;
		while (true) {
			if (this.listOfPosts == null || this.listOfPosts.isEmpty()) {
				System.out.println("Enter the suburb - R for Ringwood and T for Truganina (R/T): ");

				BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
				String l = br.readLine();

				if (l != null && l.equalsIgnoreCase("R")) {
					posts = getListOfPostIds("Ringwood, VIC, 3134", null);
					break;
				} else if (l != null && l.equalsIgnoreCase("T")) {
					posts = getListOfPostIds("Truganina, VIC, 3029", null);
					break;
				} else {
					System.err.println("Incorrect entry! Please try again. ");
					continue;
				}

			}
		}
		this.listOfPosts = posts;
		return this.getPostIdFromUser();
	}

	private String getFavoritedPostIdForUser() throws Exception {
		System.out.println("Enter the suburb - R for Ringwood and T for Truganina (R/T): ");
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		String l = br.readLine();
		if (l != null && l.equalsIgnoreCase("R")) {
			List posts = getListOfPostIds("Ringwood, VIC, 3134", null);
			for (Object post : posts) {
				System.out.println((String) post);
			}
			System.out.println("Enter one of the post IDs from above: ");
			br = new BufferedReader(new InputStreamReader(System.in));
			l = br.readLine();
		}
		return l;
	}

	public void testGetPost() throws Exception {
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		String l = getPostIdsForLocation();
		getPost(l);
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	private JSONObject getPost(String l) throws Exception {
		// TODO Auto-generated method stub
		if (l == null)
			throw new NullPointerException("Both location and item cannot be null! ");
		String nextToken = null;
		String getPostResponse = helper.sendRequest(this.apiURL, Queries.convertToGetPostAPI(l));
		JSONObject response = new JSONObject(getPostResponse);
		System.out.println(response);
		return response;
	}

	public void testGetMyFavorites() throws JSONException, IOException, Exception {
		String nextToken = null;
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		while (true) {
			String myFavoritesResponse = helper.sendRequest(this.apiURL, Queries.convertToMyFavoritesAPI(nextToken));
			JSONObject response = new JSONObject(myFavoritesResponse);
			System.out.println("Response is: " + response.toString());
			if (response.has("data")) {
				JSONObject data = response.getJSONObject("data");
				if (data.has("getMyFavorites")) {
					JSONObject myFavorites = data.getJSONObject("getMyFavorites");
					System.out.println(myFavorites.get("nextToken").getClass());

					if (myFavorites.has("nextToken")) {

						Object token = myFavorites.get("nextToken");
						if (token != null && token instanceof String)
							nextToken = (String) token;
						else
							break;

					} else
						break;
				}
			}
		}
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	private List getFavoritedPostIds() throws JSONException, IOException, Exception {
		List postIds = new ArrayList();
		String nextToken = null;
		while (true) {
			String myFavoritesResponse = helper.sendRequest(this.apiURL, Queries.convertToMyFavoritesAPI(nextToken));
			JSONObject response = new JSONObject(myFavoritesResponse);
			System.out.println("Response is: " + response.toString());
			if (response.has("data")) {
				JSONObject data = response.getJSONObject("data");
				if (data.has("getMyFavorites")) {
					JSONObject myFavorites = data.getJSONObject("getMyFavorites");
					System.out.println(myFavorites.get("nextToken").getClass());

					addMyFavoritePosts(myFavorites, "id", postIds);
					if (myFavorites.has("nextToken")) {

						Object token = myFavorites.get("nextToken");
						if (token != null && token instanceof String)
							nextToken = (String) token;
						else
							break;

					} else
						break;
				}
			}
		}
		System.out.println("After adding favorited posts: ");
		return postIds;
	}

	private void print(List postIds) {
		// TODO Auto-generated method stub

		for (Object id : postIds) {
			System.out.println((String) id);
		}
	}

	public void testSearchPostsByCoordinates(float lat, float lon, float radius) throws Exception {
		String nextToken = null;
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		while (true) {
			String searchPostsByCoordinatesResponse = helper.sendRequest(this.apiURL,
					Queries.convertToSearchPostsByCoordinatesAPI(lat, lon, radius, nextToken));
			JSONObject response = new JSONObject(searchPostsByCoordinatesResponse);
			if (response.has("data")) {
				if (response.getJSONObject("data").has("searchPostsByCoordinates")) {
					if (response.getJSONObject("data").getJSONObject("searchPostsByCoordinates").has("nextToken")
							&& !response.getJSONObject("data").getJSONObject("searchPostsByCoordinates")
									.isNull("nextToken")) {
						nextToken = response.getJSONObject("data").getJSONObject("searchPostsByCoordinates")
								.getString("nextToken");
						if (nextToken == null || nextToken.equals("null") || nextToken == "null")
							break;
					} else
						break;
				} else
					break;
			} else
				break;
		}
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	public void testGetComments() throws Exception {
		String postId = getPostIdsForLocation();
		String nextToken = null;
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		while (true) {

			String getCommentsResponse = helper.sendRequest(this.apiURL,
					Queries.convertToGetCommentsAPI(postId, nextToken));
			JSONObject response = new JSONObject(getCommentsResponse);
			if (response.has("data")) {
				if (response.getJSONObject("data").has("getComments")) {
					if (response.getJSONObject("data").getJSONObject("getComments").has("nextToken")
							&& !response.getJSONObject("data").getJSONObject("getComments").isNull("nextToken")) {
						nextToken = response.getJSONObject("data").getJSONObject("getComments").getString("nextToken");
						if (nextToken == null || nextToken.equals("null") || nextToken == "null")
							break;
					} else
						break;
				} else
					break;

			} else
				break;
		}
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	public void testMakeFavorite() throws Exception {
		// TODO Auto-generated method stub
		String postId = getPostIdsForLocation();
		JSONObject response = getPost(postId);

		String location = getFromPost(response, "location");
		String description = getFromPost(response, "description");
		String createdOn = getFromPost(response, "createdOn");
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		helper.sendRequest(this.apiURL, Mutations.convertToMakeFavoriteAPI(postId, description, location, createdOn));
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	private String getFromPost(JSONObject response, String key) {
		// TODO Auto-generated method stub
		if (response == null)
			return null;
		if (response.get("data") == null)
			return null;
		Object data = response.get("data");
		if (!(data instanceof JSONObject))
			return null;
		JSONObject getpost = response.getJSONObject("data");
		if (getpost.get("getPost") == null)
			return null;
		Object post = getpost.get("getPost");
		if (!(post instanceof JSONObject))
			return null;
		JSONObject postData = getpost.getJSONObject("getPost");
		if (postData.get(key) == null)
			return null;
		return postData.getString(key);
	}

	private void addMyFavoritePosts(JSONObject favData, String key, List ids) {
		// TODO Auto-generated method stub
		if (favData == null)
			return;

		Object items = favData.get("items");
		if (!(items instanceof JSONArray))
			return;
		JSONArray favItems = favData.getJSONArray("items");

		for (Object item : favItems) {
			JSONObject favItem = (JSONObject) item;
			if (favItem.get(key) == null)
				return;
			System.out.println("Adding in the list: " + favItem.getString(key));
			ids.add(favItem.getString(key));
		}
	}

	public void testPostComment(String comment) throws Exception {
		// TODO Auto-generated method stub
		System.out.println("Generating post IDs to comment on...");
		Thread.sleep(5000);
		String postIdToCommentOn = getPostIdsForLocation();
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		helper.sendRequest(this.apiURL, Mutations.convertToAddCommentAPI(postIdToCommentOn, comment));
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	public void testRemoveFavorite() throws Exception {
		// TODO Auto-generated method stub
		List ids = getFavoritedPostIds();
		if (ids == null || ids.isEmpty()) {
			System.out.println("No Favorited posts to remove!");
			return;
		}
		this.listOfPosts = ids;
		String postId = getPostIdFromUser();
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		helper.sendRequest(this.apiURL, Mutations.convertToRemoveFavoriteAPI(postId));
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		this.listOfPosts = null; // reset the list of posts.
	}

	public void testSharePost() throws Exception {
		// TODO Auto-generated method stub
		String postId = getPostIdsForLocation();
		if (postId == null || postId.isEmpty()) {
			System.out.println("No post to share!");
			return;
		}
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		helper.sendRequest(this.apiURL, Mutations.convertToAddSharePostAPI(postId));
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
	}

	public void testCloseAccount() throws Exception {
		// TODO Auto-generated method stub
		DPLogger.logStartTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		String searchPostsByCoordinatesResponse = helper.sendRequest(this.apiURL, Queries.convertToCloseAccountAPI());
		CachingHandler.removeCache();
		DPLogger.logEndTest(new Throwable().getStackTrace()[0].getMethodName().substring(4));
		// helper.signOut(CachingHandler.get("DEVICE_ID"));

	}

}