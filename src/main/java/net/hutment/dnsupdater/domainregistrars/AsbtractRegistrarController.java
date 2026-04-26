package net.hutment.dnsupdater.domainregistrars;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import net.hutment.dnsupdater.ipdetector.IPAddressChangeListener;
import net.hutment.dnsupdater.models.configuration.Domain;
import net.hutment.dnsupdater.models.configuration.RegistrarsAPIConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

public abstract class AsbtractRegistrarController implements IPAddressChangeListener {
	protected final Logger logger = LoggerFactory.getLogger(this.getClass().getName());
	
	protected RegistrarsAPIConfiguration config;
	protected List<Domain> domains;
	protected RestTemplate restTemplate = new RestTemplateBuilder().errorHandler(new AsbtractRegistrarController.customResponseErrorHandler()).build();
	
	public AsbtractRegistrarController(RegistrarsAPIConfiguration config, List<Domain> domains) {
		this.config = config;
		this.domains = domains;
	}
	
	protected abstract void updateDNSRecord(String ipAddress);
	
	@Override
	public void ipAddressChange(String ipAddress) {
		boolean success = false;
		try {
			updateDNSRecord(ipAddress);
			success = true;
		} catch (Exception ex) {
			try {				
				updateDNSRecord(ipAddress);
				success = true;
			} catch (Exception exx) {
				logger.error("Error: {}", exx.getMessage());
				ex.printStackTrace();	
			}			
		}
		if (success) config.setLastRequest(new Date());
	}
	
	private class customResponseErrorHandler implements ResponseErrorHandler {		
		@Override
		public boolean hasError(ClientHttpResponse response) throws IOException {
			return (response.getStatusCode() == HttpStatus.NOT_FOUND || response.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR);
		}		
		@Override
		public void handleError(ClientHttpResponse response) throws IOException {			
		}		
	}
	
	
}
