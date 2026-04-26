package net.hutment.dnsupdater.configuration;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.hutment.dnsupdater.models.configuration.ConfigurationFile;
import org.springframework.stereotype.Service;

@Service
public class ConfigurationController {
	private static final Logger logger = LoggerFactory.getLogger(ConfigurationController.class);
	
	private final String CONFIGURATION_FILE = "config.json";
	private ConfigurationFile configuration;
	
	@PostConstruct
	public void init() {
		String jsonConfig = loadFile(CONFIGURATION_FILE);
		try {
			configuration = new Gson().fromJson(jsonConfig, ConfigurationFile.class);
			logger.info("Configuration file loaded and parsed successfully");			
		} catch (JsonSyntaxException ex) {
			logger.error("Configuration file parsing error: {}", ex.getMessage());
		}
	}
	
	public ConfigurationFile getConfig() {
		return configuration;
	}
	
	private String loadFile(String fullPath) {	
		try {
			logger.info("Loading configuration file: {}", fullPath);
			Path path = Paths.get(fullPath);
			return new String(Files.readAllBytes(path));
		} catch (IOException ex) {
			logger.error("Error: {} description: {}", fullPath, ex.getMessage());			
		}
		return null;
	}
	
}
