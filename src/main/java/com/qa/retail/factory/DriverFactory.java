package com.qa.retail.factory;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Properties;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;

import com.qa.retail.exception.FrameworkException;

public class DriverFactory {
	// driver initialize/generate
	WebDriver driver;
	Properties prop;
	OptionsManager optionsManager;
	public static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<WebDriver>();

	public WebDriver initDriver(Properties prop) {
		 String browserName = prop.getProperty("browser"); // local run
		 // String browserName = System.getProperty("browser"); // CMD run
		System.out.println("Browser name is: " + browserName);

		optionsManager = new OptionsManager(prop);

		switch (browserName.toLowerCase().trim()) {
		case "chrome":
			// New Addition for RemoteWebDriver
			if(Boolean.parseBoolean(prop.getProperty("remote"))) {
				// run it on Grid
				intitRemoteDriver(browserName);
			}
			else {
				// run it on local
				// driver = new ChromeDriver(optionsManager.getChromeOptions());
				tlDriver.set(new ChromeDriver(optionsManager.getChromeOptions()));
			}
			break;
		case "firefox":
			// New Addition for RemoteWebDriver
			if(Boolean.parseBoolean(prop.getProperty("remote"))) {
				// run it on Grid
				intitRemoteDriver(browserName);
			}
			else {
				// run it on local
				// driver = new FirefoxDriver(optionsManager.getFirefoxOptions());
				tlDriver.set(new FirefoxDriver(optionsManager.getFirefoxOptions()));
			}
			break;
		case "edge":
			// New Addition for RemoteWebDriver
			if(Boolean.parseBoolean(prop.getProperty("remote"))) {
				// run it on Grid
				intitRemoteDriver(browserName);
			}
			else {
				// run it on local
				// driver = new EdgeDriver(optionsManager.getEdgeOptions());
				tlDriver.set(new EdgeDriver(optionsManager.getEdgeOptions()));
			}
			break;
		case "safari":
			// driver = new SafariDriver();
			tlDriver.set(new SafariDriver());
			break;
		default:
			System.out.println("Please pass the right browser name ... " + browserName);
			throw new FrameworkException("No Browser Found ...");
		}
		getDriver().manage().deleteAllCookies();
		getDriver().manage().window().maximize();
		getDriver().get(prop.getProperty("url"));
		return getDriver();
	}
	
	// Newly added method for RemoteWebDriver
	// Y private?: Because we don't want to give direct access to this method
	// The purpose of this method is to run the test on GRID
	private void intitRemoteDriver(String browserName) {
		System.out.println("Running the TESTS on GRID with browser: " + browserName);
		try {
		switch (browserName.toLowerCase().trim()) {
		case "chrome":
			tlDriver.set(new RemoteWebDriver(new URL(prop.getProperty("huburl")), optionsManager.getChromeOptions()));
			break;
		case "edge":
			tlDriver.set(new RemoteWebDriver(new URL(prop.getProperty("huburl")), optionsManager.getEdgeOptions()));
			break;
		case "firefox":
			tlDriver.set(new RemoteWebDriver(new URL(prop.getProperty("huburl")), optionsManager.getFirefoxOptions()));
			break;
		default:
			System.out.println("Invalid browser name. Cannot execute tests on Selenium Grid.");
			break;
			// we can also throw this exception
            // throw new IllegalArgumentException("Unsupported browser: " + browserName);
		}
		} 
		catch(MalformedURLException e) {
			throw new RuntimeException("Invalid Selenium Grid URL", e);
		}
	}
	
	/*  new URL(): The constructor URL(String) is deprecated since version 20
	 	You can fix it by using URI first and then converting it to URL using .toURL().
		Replace: new URL(prop.getProperty("huburl"))
		With: URI.create(prop.getProperty("huburl")).toURL()
		Why use URI?
		   :: URI.create() creates a URI object from the URL string.
		   :: .toURL() converts the URI into a URL object.
		   :: RemoteWebDriver accepts the URL object.
		One small improvement: You can also remove the try-catch and MalformedURLException handling 
		if you use URI.create() directly, since invalid URI syntax throws IllegalArgumentException instead.
	 */

	// Updated RemoteWebDriver initialization method:
//	private void initRemoteDriverxxx(String browserName) {
//	    System.out.println("Running the TESTS on GRID with browser: " + browserName);
//	    try {
//	        URL gridUrl = URI.create(prop.getProperty("huburl")).toURL();
//	        switch (browserName.toLowerCase().trim()) {
//	        case "chrome":
//	            tlDriver.set(new RemoteWebDriver(gridUrl, optionsManager.getChromeOptions()));
//	            break;
//	        case "edge":
//	            tlDriver.set(new RemoteWebDriver(gridUrl, optionsManager.getEdgeOptions()));
//	            break;
//	        case "firefox":
//	            tlDriver.set(new RemoteWebDriver(gridUrl, optionsManager.getFirefoxOptions()));
//	            break;
//	        default:
//	            throw new IllegalArgumentException("Unsupported browser: " + browserName);
//	        }
//	    } catch (MalformedURLException e) {
//	        throw new RuntimeException("Invalid Selenium Grid URL", e);
//	    }
//	}
		
	public static WebDriver getDriver() {
		return tlDriver.get();
	}

	public Properties initProp() {
		// mvn clean install -Denv="qa"
		// mvn clean install
		FileInputStream ip = null;
		prop = new Properties();
		// read different env names --> System + getProperty
		String envName = System.getProperty("env");
		System.out.println("Env name is: " + envName);

		try {
			if (envName == null) {
				System.out.println("Your env is null ... hence running the tests on QA env.");
				ip = new FileInputStream("./src/test/resources/config/config.qa.properties");
			} else {
				switch (envName.toLowerCase().trim()) {
				case "qa":
					ip = new FileInputStream("./src/test/resources/config/config.qa.properties");
					break;
				case "stage":
					ip = new FileInputStream("./src/test/resources/config/config.stage.properties");
					break;
				case "uat":
					ip = new FileInputStream("./src/test/resources/config/config.uat.properties");
					break;
				case "dev":
					ip = new FileInputStream("./src/test/resources/config/config.dev.properties");
					break;
				case "prod":
					ip = new FileInputStream("./src/test/resources/config/config.properties");
					break;
				default:
					System.out.println("Please pas the right environment name ... " + envName);
					throw new FrameworkException("Wrong Env Name: " + envName);
				}
			}
		} catch (FileNotFoundException e) {

		}
		try {
			prop.load(ip);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return prop;
	}

}