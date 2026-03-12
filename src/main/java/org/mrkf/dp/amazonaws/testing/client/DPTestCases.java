/**
 * 
 */
package org.mrkf.dp.amazonaws.testing.client;

import java.util.ArrayList;
import java.util.List;

/**
 * @author iamra
 *
 */
public class DPTestCases{
	
	private List testCases = new ArrayList();
	
	public List getTestCases() {
		return this.testCases;
	}
	
	public void createProdMenu() {
		testCases.add(new MenuMethodMap("Get My Posts", "testGetMyPost"));
		testCases.add(new MenuMethodMap("Get My Favorites", "testGetMyFavorites"));
		testCases.add(new MenuMethodMap("Get A Post", "testGetPost"));
		testCases.add(new MenuMethodMap("Search By Location", "testSearchPostsByLocation"));
		testCases.add(new MenuMethodMap("Search By Coordinates", "testSearchPostsByCoordinates"));
		testCases.add(new MenuMethodMap("Suggest Searchable Location", "testSuggestSearchableLocation"));
		testCases.add(new MenuMethodMap("Suggest Searchable Item", "testSuggestSearchableItem"));
		testCases.add(new MenuMethodMap("Get Comments", "testGetComments"));
	}
	
	public void createNonProdMenu() {
		createProdMenu();
		testCases.add(new MenuMethodMap("Upload Post", "testAddPost"));
		testCases.add(new MenuMethodMap("Post Comment", "testPostComment"));
		testCases.add(new MenuMethodMap("Make Favorite", "testMakeFavorite"));
		testCases.add(new MenuMethodMap("Remove Favorite", "testRemoveFavorite"));
		testCases.add(new MenuMethodMap("Share Post", "testSharePost"));
		testCases.add(new MenuMethodMap("Close Account", "testCloseAccount"));
	}
	
	public String getMethodName(int index) {
		MenuMethodMap map = (MenuMethodMap)testCases.get(index);
		return map.getMethodName();
	}
	
	public String getMenuItemName(int index) { 
		MenuMethodMap map = (MenuMethodMap)testCases.get(index);
		return map.getMenuItem();
	}
		
	class MenuMethodMap{
		
		public MenuMethodMap(String menuItem, String methodName) {
			super();
			this.menuItem = menuItem;
			this.methodName = methodName;
		}
		
		private String menuItem;
		public String getMenuItem() {
			return menuItem;
		}
		public void setMenuItem(String menuItem) {
			this.menuItem = menuItem;
		}
		public String getMethodName() {
			return methodName;
		}
		public void setMethodName(String methodName) {
			this.methodName = methodName;
		}
		private String methodName;
	}
}