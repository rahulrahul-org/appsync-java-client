package org.mrkf.dp.amazonaws.appsync.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;

import org.mrkf.dp.utils.DPLogger;

import com.amazonaws.AmazonClientException;
import com.amazonaws.SdkBaseException;
import com.amazonaws.http.HttpResponse;
import com.amazonaws.http.HttpResponseHandler;

public class AppSyncServiceErrorHandler implements HttpResponseHandler<AmazonClientException> {

	int statusCode = 200;
	
	public int getStatusCode() {
		return this.statusCode;
	}
	
	

	@Override
	public boolean needsConnectionLeftOpen() {
		// TODO Auto-generated method stub
		return false;
	}


	@Override
	public AmazonClientException handle(HttpResponse response) throws Exception {
		// TODO Auto-generated method stub
		this.statusCode = response.getStatusCode();
		String errorType = response.getHeaders().get("x-amzn-ErrorType");
		System.out.println("Response Code: " + statusCode);
		
		DPLogger.logError(constructErrorResponse(response), this.getClass().getName(), this.getClass().getMethods()[0].getName());
		return new AmazonClientException("Exception occured");
	}
	
	private String constructErrorResponse(HttpResponse response) throws IOException {
		BufferedReader reader = new BufferedReader(new InputStreamReader(response.getContent()));
		String responseS = new String();
		String line = reader.readLine();
		while(line != null) {
			line = reader.readLine();
			responseS += line;
		}
		StringBuffer buff  = new StringBuffer();
		buff.append("HEADERS: ").append("Code: ").append(statusCode).append(" Type: ").append(response.getHeaders().get("x-amzn-ErrorType"));
		buff.append("\n").append("BODY: ").append(responseS);
		return buff.toString();
	}
	
}
