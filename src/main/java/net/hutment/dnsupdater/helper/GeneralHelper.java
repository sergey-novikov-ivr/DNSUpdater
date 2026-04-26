package net.hutment.dnsupdater.helper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class GeneralHelper {
	
	private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
	
	public static Gson getGson() {
		return gson;
	}
	
}
