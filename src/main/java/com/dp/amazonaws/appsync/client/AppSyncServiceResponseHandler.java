package com.dp.amazonaws.appsync.client;

import java.io.InputStream;

import com.amazonaws.http.HttpResponse;
import com.amazonaws.http.HttpResponseHandler;

public class AppSyncServiceResponseHandler implements HttpResponseHandler<String>{

	@Override
	public String handle(HttpResponse response) throws Exception {
		// TODO Auto-generated method stub
		
		InputStream sis = response.getContent();
		byte[] b = sis.readAllBytes();
		System.out.println("ResponseHandler.handle" + new String(b));
		return new String(b);
	}

	@Override
	public boolean needsConnectionLeftOpen() {
		// TODO Auto-generated method stub
		return false;
	}
	
}
