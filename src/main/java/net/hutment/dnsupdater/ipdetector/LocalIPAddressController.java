package net.hutment.dnsupdater.ipdetector;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class LocalIPAddressController {

	
	public List<InetAddress> getIPAddresses() throws SocketException {
		List<InetAddress> response = new ArrayList<>();
		Enumeration<NetworkInterface> netInts = NetworkInterface.getNetworkInterfaces();
		for (NetworkInterface netInt : Collections.list(netInts)) {
			if (netInt.isUp() && !netInt.isLoopback()) {
				for (InetAddress inetAddress : Collections.list(netInt.getInetAddresses())) {
					if (inetAddress.isLoopbackAddress() || inetAddress.isLinkLocalAddress() || inetAddress.isMulticastAddress()) {
						continue;
					} else {
						String address = inetAddress.getHostAddress().toString();
						if (address.startsWith("fd") == false) response.add(inetAddress);
					}
				}
			}
		}
		return response;
	}
	
}
