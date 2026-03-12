package org.mrkf.dp.amazonaws.appsync.utils;

import java.io.InputStream;

import org.mrkf.dp.utils.DPLogger;

import com.amazonaws.http.HttpResponse;
import com.amazonaws.http.HttpResponseHandler;

public class AppSyncServiceResponseHandler implements HttpResponseHandler<String>{

	@Override
	public String handle(HttpResponse response) throws Exception {
		// TODO Auto-generated method stub
		
		InputStream sis = response.getContent();
		byte[] b = sis.readAllBytes();
		DPLogger.logInfo(new String(b), this.getClass().getName(), new Throwable().getStackTrace()[0].getMethodName());
		System.out.println("ResponseHandler.handle" + new String(b));
		return new String(b);
	}

	@Override
	public boolean needsConnectionLeftOpen() {
		// TODO Auto-generated method stub
		return false;
	}
	
}
