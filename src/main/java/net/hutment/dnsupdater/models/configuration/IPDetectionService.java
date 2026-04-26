package net.hutment.dnsupdater.models.configuration;

import net.hutment.dnsupdater.models.configuration.services.LocalAddressService;
import net.hutment.dnsupdater.models.configuration.services.UPNPService;
import net.hutment.dnsupdater.models.configuration.services.WebService;

public class IPDetectionService {
	
	protected LocalAddressService local;
	protected UPNPService upnp;
	protected WebService web;
	protected Integer checkInterval;
	
	public UPNPService getUpnp() {
		return upnp;
	}

	public void setUpnp(UPNPService upnp) {
		this.upnp = upnp;
	}

	public WebService getWeb() {
		return web;
	}

	public void setWeb(WebService web) {
		this.web = web;
	}

	public Integer getCheckInterval() {
		return checkInterval;
	}

	public void setCheckInterval(Integer checkInterval) {
		this.checkInterval = checkInterval;
	}
	
		
}
