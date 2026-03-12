package org.mrkf.dp.amazonaws.appsync.schema;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.json.JSONObject;

public class APIRequest {

	public String getQueryType() {
		return queryType;
	}

	public void setQueryType(String queryType) {
		this.queryType = queryType;
	}

	public String getApiName() {
		return apiName;
	}

	public void setApiName(String apiName) {
		this.apiName = apiName;
	}

	public JSONObject getInput() {
		return input;
	}

	public void setInput(JSONObject input) {
		this.input = input;
	}

	public Map<String, String> getAttributesInput() {
		return attributesInput;
	}

	public void setAttributesInput(Map<String, String> attributesInput) {
		this.attributesInput = attributesInput;
	}

	public int getLimit() {
		return limit;
	}

	public void setLimit(int limit) {
		this.limit = limit;
	}

	public String getNextToken() {
		return nextToken;
	}

	public void setNextToken(String nextToken) {
		this.nextToken = nextToken;
	}

	public List getOutput() {
		return output;
	}

	public void setOutput(List output) {
		this.output = output;
	}

	public String getInputKey() {
		return inputKey;
	}

	public void setInputKey(String inputKey) {
		this.inputKey = inputKey;
	}

	public String toString() {
		StringBuffer buff = new StringBuffer();
		buff = includeInput(buff);
		buff = includeAttributes(buff);
		buff = includeLimit(buff);
		buff = includeNextToken(buff);
		buff.append(") ");
		buff = includeOutputs(buff);
		return buff.toString();
	}

	private StringBuffer includeOutputs(StringBuffer buff) {
		// TODO Auto-generated method stub
		// buff.append("{ ");
		if (output != null)
			traverseListOutput(output, buff);
		// buff.append("} ");

		// We need to close the bracket started at the beginning = 'query MyQuery {
		// input: ...'
		buff.append(" }");
		return buff;
	}

	private void traverseListOutput(List outputList, StringBuffer buff) {
		for (Object result : outputList) {
			if (result instanceof String) {
				if (outputList.indexOf(result) == 0)
					buff.append("{ ");
				buff.append(result).append(" ");
				if (outputList.indexOf(result) == outputList.size() - 1)
					buff.append("} ");
			}
			if (result instanceof List) {
				List results = (List) result;
				traverseListOutput(results, buff);
				if (outputList.indexOf(results) == outputList.size() - 1)
					buff.append("} ");
			}

		}

	}

	private StringBuffer includeNextToken(StringBuffer buff) {
		// TODO Auto-generated method stub
		if (nextToken != null) {
			if (!buff.isEmpty()) {
				buff.append(", ");
			}
			buff.append("nextToken: ").append("\"" + nextToken + "\"");
		}
		return buff;
	}

	private StringBuffer includeLimit(StringBuffer buff) {
		// TODO Auto-generated method stub

		if (limit != 0) {
			if (!buff.isEmpty()) {
				buff.append(", ");
			}
			buff.append("limit: ").append(limit);
		}
		return buff;
	}

	private StringBuffer includeAttributes(StringBuffer buff) {
		// TODO Auto-generated method stub

		if (attributesInput != null && !attributesInput.isEmpty()) {
			if (!buff.isEmpty()) {
				buff.append(", ");
			}
			Set<String> keySet = attributesInput.keySet();
			buff.append(this.queryType).append(" ").append(this.apiName).append(" { ").append(this.apiName).append("(");
			for (String key : keySet) {
				buff.append(key);
				buff.append(": ").append("\"").append(attributesInput.get(key)).append("\"").append(", ");
			}
			buff.deleteCharAt(buff.length() - 2);
		}
		return buff;
	}

	private StringBuffer includeInput(StringBuffer buff) {
		// TODO Auto-generated method stub
		if (input != null) {
			buff.append(this.queryType).append(" ").append(this.apiName).append(" { ").append(this.apiName)
					.append("(" + this.getInputKey() + ": ");
			String inputString = input.toString();
			inputString = inputString.replaceAll("\\\"(\\w+)\\\"\\:", "$1:");
			System.out.println("After ReplaceAll: " + inputString);
			buff.append(inputString);
		}
		return buff;
	}

	private String queryType;
	private String apiName;

	private JSONObject input;
	private String inputKey = "input";

	private Map<String, String> attributesInput;

	private int limit;
	private String nextToken;

	private List output;
}