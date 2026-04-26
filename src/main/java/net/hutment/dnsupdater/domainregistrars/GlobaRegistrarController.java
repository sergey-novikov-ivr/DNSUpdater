package net.hutment.dnsupdater.domainregistrars;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.hutment.dnsupdater.configuration.ConfigurationController;
import net.hutment.dnsupdater.ipdetector.ExternalIPAddressController;
import net.hutment.dnsupdater.models.configuration.ConfigurationFile;
import net.hutment.dnsupdater.models.configuration.Domain;
import net.hutment.dnsupdater.models.configuration.DomainRegistrars;
import static net.hutment.dnsupdater.models.configuration.DomainRegistrars.godaddy;
import static net.hutment.dnsupdater.models.configuration.DomainRegistrars.nameSilo;
import net.hutment.dnsupdater.models.configuration.RegistrarsAPIConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GlobaRegistrarController {
	private static final Logger logger = LoggerFactory.getLogger(GlobaRegistrarController.class);
	
	@Autowired protected ConfigurationController configurationController;
	@Autowired protected ExternalIPAddressController externalIPAddressController;
	
	@PostConstruct
	public void init() {		
		Map<DomainRegistrars, RegistrarsAPIConfiguration> regConfig = configurationController.getConfig().getDomainRegistrarsConfiguration();
		regConfig.forEach((key, value) -> {
			if (value.getDisabled() == false) {
				ConfigurationFile config = configurationController.getConfig();
				List<Domain> rawDomains = (config.getDomains() != null && config.getDomains().get(key) != null) ? config.getDomains().get(key) : new ArrayList<>();
				List<Domain> domains = getOnlyActiveDomains(rawDomains);
				switch (key) {
					case nameSilo:						
						externalIPAddressController.addListener(new NameSiloController(value, domains));
						break;
					case godaddy:
						externalIPAddressController.addListener(new GoDaddyController(value, domains));
						break;
				}
				logger.info("----------------------------------------------------------");
				logger.info("Registrar {} started", key);
				logger.info("Host API: {}",		value.getHost());
				logger.info("API key: {}",		value.getKey());
				logger.info("API secret: {}",	value.getSecret());
			}
		});		
	}
	
	/*
		PRIVATE METHODS
	*/
	private List<Domain> getOnlyActiveDomains(List<Domain> domains) {
		return domains.stream().filter(item -> item.getDisabled() == false).collect(Collectors.toList());		
	}
	
}
