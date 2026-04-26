package net.hutment.dnsupdater.domainregistrars;

import com.google.gson.Gson;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.hutment.dnsupdater.helper.GeneralHelper;
import net.hutment.dnsupdater.models.configuration.Domain;
import net.hutment.dnsupdater.models.configuration.RegistrarsAPIConfiguration;
import net.hutment.dnsupdater.models.domainregistrars.namesilo.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;

public class NameSiloController extends AsbtractRegistrarController {
    private static final Logger logger = LoggerFactory.getLogger(NameSiloController.class);	

	private final String VERSION = "1";
	private final String TYPE = "json";
	private final Integer MINIMUM_TTL = 3600;
	
	private final Map<String, List<ResourceRecord>> dnsRecords = new HashMap<>(); // Cache
	
	public NameSiloController(RegistrarsAPIConfiguration config, List<Domain> domains) {
		super(config, domains);
	}	

	@Override
	protected void updateDNSRecord(String ipAddress) {
		logger.info("Start update DNS records");
		for (Domain domain : domains) {
			String id = getId(domain);
			logger.info("Domain id: {} for domain name: {}", id, domain.getDomain());
			if (id != null) {
				updateA(domain, ipAddress, id);
			}
		}
		// Clear the cache
		dnsRecords.clear();		
	}
	
	/*
		PRIVATE METHODS
	*/
	private String getId(Domain domain) {
		String domainName = domain.getDomain();
		String hostNameForSiloAPI = getHostName(domain);		
		String type = domain.getType();
		List<ResourceRecord> records = null;
		if (dnsRecords.containsKey(domainName) == false) {
			UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(config.getHost() + "/api/dnsListRecords")    
				.queryParam("version", VERSION)
				.queryParam("type", TYPE)
				.queryParam("key", config.getKey())
				.queryParam("domain", domainName);
			Response response = sendRequest(uriBuilder);                        
			if (response != null && response.getReply() != null && response.getReply().getResource_record() != null) {
				records = response.getReply().getResource_record();
				dnsRecords.put(domainName, records);
			}
		} else {
			logger.info("Domain '{}' found in the cache!", domainName);
			records = dnsRecords.get(domainName);
		}		
		if (records != null && !records.isEmpty()) {
			for (ResourceRecord record : records) {				
				//logger.info("Host: {} Record id: {} Record type: {}", record.getHost(), record.getRecord_id(), record.getType());				
				if (hostNameForSiloAPI.equals(record.getHost()) && type.equals(record.getType())) {
					return record.getRecord_id();
				}
			}			
		}		
		return null;
	}
	
	private String getHostName(Domain domainObj) {
		String name = domainObj.getName();
		if (name.equals("")) name = "@";
		return name;
	}
	
	private String getHostNameOLD(Domain domainObj) {
		String name = domainObj.getName();
		String domain = domainObj.getDomain();
		if (name.equals("@")) name = "";
		if (domain.equals(name)) return domain;
		if (name.equals("")) return domain;
		return name + "." + domain;
	}
	
	private void updateA(Domain domain, String ipAddress, String id) {
		Integer ttl = (domain.getTtl() < MINIMUM_TTL) ? MINIMUM_TTL : domain.getTtl();		
		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(config.getHost() + "/api/dnsUpdateRecord")    
			.queryParam("version", VERSION)
			.queryParam("type", TYPE)
			.queryParam("key", config.getKey())
			.queryParam("domain", domain.getDomain())
			.queryParam("rrvalue", ipAddress)
			.queryParam("rrttl", Integer.toString(ttl))
			.queryParam("rrhost", (domain.getName() == null) ? "" : domain.getName())
			.queryParam("rrid", id);		
		Response response = sendRequest(uriBuilder);		
	}

	private HttpHeaders getHeader() {
		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.setContentType(MediaType.APPLICATION_JSON);
		httpHeaders.set("User-Agent", "DNSUpdater");
		httpHeaders.set("Connection", "close");
		return httpHeaders;
	}
	
	private Response sendRequest(UriComponentsBuilder uriBuilder) {
		HttpEntity<List> entity = new HttpEntity<>(getHeader());		
		ResponseEntity<String> rawResponse = restTemplate.exchange(uriBuilder.toUriString(), HttpMethod.GET, entity, String.class);
		logger.info("Request URI: {}", uriBuilder.toUriString());
		if (rawResponse != null && rawResponse.getStatusCode().is2xxSuccessful()) {
			Response response = GeneralHelper.getGson().fromJson(rawResponse.getBody(), Response.class);			
			logger.info("Response: {}", GeneralHelper.getGson().toJson(response));
			return response;
		} else {
			logger.error("Request: {}", GeneralHelper.getGson().toJson(entity));
			logger.error("Response: {}", rawResponse.getBody());
		}
		return null;		
	}
	

}
