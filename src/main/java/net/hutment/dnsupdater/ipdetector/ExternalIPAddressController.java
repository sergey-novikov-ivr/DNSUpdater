package net.hutment.dnsupdater.ipdetector;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.hutment.dnsupdater.configuration.ConfigurationController;
import net.hutment.dnsupdater.models.configuration.IPDetectionService;
import net.hutment.dnsupdater.models.configuration.services.WebService.Host;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ExternalIPAddressController {
	private static final Logger logger = LoggerFactory.getLogger(ExternalIPAddressController.class);
	
	@Autowired private ConfigurationController configurationController;
	
	private String externalIPAddress;
	private IPDetectionService ipDetectionServiceConfig;
	private List<IPAddressChangeListener> listeners = new ArrayList<>();
	
	private final long START_DELAY = 10000;
	
	@PostConstruct
	public void init() {
		TimerTask timerTask = new CustomTimerTask();
        Timer timer = new Timer(true);		
		ipDetectionServiceConfig = configurationController.getConfig().getIpDetectionService();		
        timer.scheduleAtFixedRate(timerTask, START_DELAY, ipDetectionServiceConfig.getCheckInterval());
        logger.info("ExternalIPAddressController started");
	}
	
	public final void addListener(IPAddressChangeListener newListener) {
        listeners.add(newListener);
    }
	
	private String getIPAddress(String message) {
        if (message == null) return null;
        Pattern p = Pattern.compile("((25[0-5]|2[0-4][0-9]|[1][0-9][0-9]|[1-9][0-9]{0,1})\\.){3}(25[0-5]|2[0-4][0-9]|[1][0-9][0-9]|[1-9][0-9]{0,1})", Pattern.MULTILINE);
        Matcher m = p.matcher(message);
        if (m.find()) {
            return m.group();
        } else {
            return null;
        }
    }
	
	private final void notifyListeners(String ipAddress) {
        for (IPAddressChangeListener listener : listeners) {
			listener.ipAddressChange(ipAddress);            
        }
    }

	public String getIPAddress() {
		return this.externalIPAddress;
	}
	
	class CustomTimerTask extends TimerTask {

		@Override
		public void run() {			
			for (Host host: ipDetectionServiceConfig.getWeb().getHosts()) {
				try {
					host.setLastRequest(new Date());
					URL url = new URL(host.getUrl());
					URLConnection con = url.openConnection();
					con.setReadTimeout(ipDetectionServiceConfig.getWeb().getReadTimeout());
					con.setConnectTimeout(ipDetectionServiceConfig.getWeb().getConnectionTimeout());
					BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
					String body = "";
					String inputLine;
					while ((inputLine = in.readLine()) != null) {
						body  = body + inputLine;
					}
					String currentExternalIPAddress = getIPAddress(body);
					host.setActive(true);					
					if (currentExternalIPAddress == null) {
						logger.debug("Service: {} IP-Address didn't find", host.getUrl());
					} else {						
						if (currentExternalIPAddress.equals(externalIPAddress) == false) {
							logger.info("New IP-address detected: {}", currentExternalIPAddress);
							notifyListeners(currentExternalIPAddress);							
						}
						externalIPAddress = currentExternalIPAddress;
						break;
					}
				} catch (java.net.SocketTimeoutException ex) {
					host.setActive(false);
					logger.error("Socket timeout: {}", host.getUrl());
				} catch (Exception ex) {
					logger.error("Connection error: [{}] {}", host.getUrl(), ex.getMessage());
					host.setActive(false);
					ex.printStackTrace();
				}
			}
		}
		
	}
	
}
