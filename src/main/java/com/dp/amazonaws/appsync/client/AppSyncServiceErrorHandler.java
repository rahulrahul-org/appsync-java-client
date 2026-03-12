package com.dp.amazonaws.appsync.client;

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
		return new AmazonClientException("Exception occured");
	}

}
