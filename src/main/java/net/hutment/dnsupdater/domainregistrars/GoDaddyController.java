package net.hutment.dnsupdater.domainregistrars;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import net.hutment.dnsupdater.models.configuration.Domain;
import net.hutment.dnsupdater.models.domainregistrars.godaddy.Body;
import net.hutment.dnsupdater.models.domainregistrars.godaddy.Response;
import net.hutment.dnsupdater.helper.GeneralHelper;
import net.hutment.dnsupdater.models.configuration.RegistrarsAPIConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

public class GoDaddyController extends AsbtractRegistrarController  {
	private static final Logger logger = LoggerFactory.getLogger(GoDaddyController.class);
	
	public GoDaddyController(RegistrarsAPIConfiguration config, List<Domain> domains) {
		super(config, domains);
	}	

	/*
		PRIVATE METHODS
	*/
	protected void updateDNSRecord(String ipAddress) {
		for (Domain oneDomain : domains) {
			List<Body> bodies = new ArrayList<>();
			bodies.add(createBodyObject(ipAddress, oneDomain));
			update(bodies, oneDomain.getDomain(), oneDomain.getType(), oneDomain.getName());
			bodies.clear();
		}		
	}	
	
	private Body createBodyObject(String ipAddress, Domain oneDomain) {
		Body body = new Body();				
		body.setType(oneDomain.getType());
		body.setName(oneDomain.getName());
		body.setTtl(oneDomain.getTtl());
		body.setData(ipAddress);		
		return body;
	}
	
	private void update(List<Body> bodies, String domain, String type, String name) {
		HttpEntity<List> entity = new HttpEntity<>(bodies, getHeader());
		String url = String.format("/v1/domains/%s/records/%s/%s", domain, type, name);		
		ResponseEntity<Response> response = restTemplate.exchange(config.getHost() + url, HttpMethod.PUT, entity, Response.class);
		if (response.getStatusCode() != HttpStatus.OK) {
			logger.error("Request: {}", GeneralHelper.getGson().toJson(entity));			
			logger.error("Response: {}", GeneralHelper.getGson().toJson(response));
		} else {
			config.setLastRequest(new Date());
			logger.info("DNS record: '{}' name: '{}' for domain: '{}' updated", type, name, domain);
		}
	}
	
	private HttpHeaders getHeader() {
		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.setContentType(MediaType.APPLICATION_JSON);
		httpHeaders.set("User-Agent", "DNSUpdater");
		httpHeaders.set("Connection", "close");
		String authorization = String.format("sso-key %s:%s", config.getKey(), config.getSecret());
		httpHeaders.set("Authorization", authorization);		
		return httpHeaders;
	}
	
	
}
