package net.hutment.dnsupdater.controller;

import net.hutment.dnsupdater.configuration.ConfigurationController;
import net.hutment.dnsupdater.ipdetector.ExternalIPAddressController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class MainPage {
	
	@Autowired private ConfigurationController configurationController;
	@Autowired private ExternalIPAddressController externalIPAddressController;
	
	@RequestMapping(value = "/", method = RequestMethod.GET)
	public ModelAndView main() {
		ModelAndView model = new ModelAndView("index");		
		model.addObject("config", configurationController.getConfig());
		model.addObject("currentIPAddress", externalIPAddressController.getIPAddress());		
		return model;				
	}
	
}
