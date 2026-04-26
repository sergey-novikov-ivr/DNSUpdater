package net.hutment.dnsupdater.models.configuration.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class WebService {
	
	protected List<Host> hosts = new ArrayList<>();
	protected Integer connectionTimeout;
	protected Integer readTimeout;

	public static class Host {
		
		protected String url;
		protected Boolean active;
		protected Date lastRequest;

		public String getUrl() {
			return url;
		}

		public void setUrl(String url) {
			this.url = url;
		}

		public Boolean getActive() {
			return active;
		}

		public void setActive(Boolean active) {
			this.active = active;
		}

		public Date getLastRequest() {
			return lastRequest;
		}

		public void setLastRequest(Date lastRequest) {
			this.lastRequest = lastRequest;
		}		
		
	}

	public List<Host> getHosts() {
		return hosts;
	}

	public void setHosts(List<Host> hosts) {
		this.hosts = hosts;
	}

	public Integer getConnectionTimeout() {
		return connectionTimeout;
	}

	public void setConnectionTimeout(Integer connectionTimeout) {
		this.connectionTimeout = connectionTimeout;
	}

	public Integer getReadTimeout() {
		return readTimeout;
	}

	public void setReadTimeout(Integer readTimeout) {
		this.readTimeout = readTimeout;
	}
	
}
