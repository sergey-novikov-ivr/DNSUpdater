package net.hutment.dnsupdater.models.configuration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigurationFile {

	protected IPDetectionService ipDetectionService;
	protected Map<DomainRegistrars, RegistrarsAPIConfiguration> domainRegistrarsConfiguration = new HashMap<>();
	protected Map<DomainRegistrars, List<Domain>> domains = new HashMap<>();	

	public IPDetectionService getIpDetectionService() {
		return ipDetectionService;
	}

	public void setIpDetectionService(IPDetectionService ipDetectionService) {
		this.ipDetectionService = ipDetectionService;
	}

	public Map<DomainRegistrars, RegistrarsAPIConfiguration> getDomainRegistrarsConfiguration() {
		return domainRegistrarsConfiguration;
	}

	public void setDomainRegistrarsConfiguration(Map<DomainRegistrars, RegistrarsAPIConfiguration> domainRegistrarsConfiguration) {
		this.domainRegistrarsConfiguration = domainRegistrarsConfiguration;
	}

	public Map<DomainRegistrars, List<Domain>> getDomains() {
		return domains;
	}

	public void setDomains(Map<DomainRegistrars, List<Domain>> domains) {
		this.domains = domains;
	}
	
	
}
