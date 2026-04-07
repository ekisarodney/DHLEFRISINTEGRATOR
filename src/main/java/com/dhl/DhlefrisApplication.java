package com.dhl;

import static com.dhl.config.Constants.SystemPathtoInstallation;

import java.io.File;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@IntegrationComponentScan
@EnableIntegration
@EnableScheduling
public class DhlefrisApplication {

	public static void main(String[] args) {
		String desktopPath = SystemPathtoInstallation + "";
		String desktopPath1 = SystemPathtoInstallation + "/output";
		String desktopPath2 = SystemPathtoInstallation + "/input";
		String desktopPath4 = SystemPathtoInstallation + "/syserrors";
		String desktopPath3 = SystemPathtoInstallation + "/failedinput";
		String desktopPath5 = SystemPathtoInstallation + "/output/IAS";
		String desktopPath6 = SystemPathtoInstallation + "/output/IBS";
		String desktopPath7 = SystemPathtoInstallation + "/backup";
		String desktopPath8 = SystemPathtoInstallation + "/backup/IAS";
		String desktopPath9 = SystemPathtoInstallation + "/backup/IBS";
		String desktopPath10 = SystemPathtoInstallation + "/backup/IAS/originals";
		String desktopPath11 = SystemPathtoInstallation + "/backup/IAS/successes";
		String desktopPath12 = SystemPathtoInstallation + "/backup/IAS/failures";
		String desktopPath13 = SystemPathtoInstallation + "/backup/IBS/originals";
		String desktopPath14 = SystemPathtoInstallation + "/backup/IBS/successes";
		String desktopPath15 = SystemPathtoInstallation + "/backup/IBS/failures";
		String desktopPath16 = SystemPathtoInstallation + "/cnoriginaltxtfilestolearn";
		String desktopPath17 = SystemPathtoInstallation + "/cnoriginalfileslearnedoutputlog";

		desktopPath = desktopPath.replace("\\", "/");
		desktopPath1 = desktopPath1.replace("\\", "/");
		desktopPath2 = desktopPath2.replace("\\", "/");
		desktopPath3 = desktopPath3.replace("\\", "/");
		desktopPath4 = desktopPath4.replace("\\", "/");
		desktopPath5 = desktopPath5.replace("\\", "/");
		desktopPath6 = desktopPath6.replace("\\", "/");
		desktopPath7 = desktopPath7.replace("\\", "/");
		desktopPath8 = desktopPath8.replace("\\", "/");
		desktopPath9 = desktopPath9.replace("\\", "/");
		desktopPath10 = desktopPath10.replace("\\", "/");
		desktopPath11 = desktopPath11.replace("\\", "/");
		desktopPath12 = desktopPath12.replace("\\", "/");
		desktopPath13 = desktopPath13.replace("\\", "/");
		desktopPath14 = desktopPath14.replace("\\", "/");
		desktopPath15 = desktopPath15.replace("\\", "/");
		desktopPath16 = desktopPath16.replace("\\", "/");
		File directory = new File(desktopPath);
		File directory1 = new File(desktopPath1);
		File directory2 = new File(desktopPath2);
		File directory3 = new File(desktopPath3);
		File directory4 = new File(desktopPath4);
		File directory5 = new File(desktopPath5);
		File directory6 = new File(desktopPath6);
		File directory7 = new File(desktopPath7);
		File directory8 = new File(desktopPath8);
		File directory9 = new File(desktopPath9);
		File directory10 = new File(desktopPath10);
		File directory11 = new File(desktopPath11);
		File directory12 = new File(desktopPath12);
		File directory13 = new File(desktopPath13);
		File directory14 = new File(desktopPath14);
		File directory15 = new File(desktopPath15);
		File directory16 = new File(desktopPath16);
		File directory17 = new File(desktopPath17);
		System.out.println("Folders created in " + desktopPath);
		if (!directory.exists()) {
			directory.mkdir();
		}
		if (!directory1.exists()) {
			directory1.mkdir();
		}
		if (!directory2.exists()) {
			directory2.mkdir();
		}
		if (!directory3.exists()) {
			directory3.mkdir();
		}
		if (!directory4.exists()) {
			directory4.mkdir();
		}
		if (!directory5.exists()) {
			directory5.mkdir();
		}
		if (!directory6.exists()) {
			directory6.mkdir();
		}
		if (!directory7.exists()) {
			directory7.mkdir();
		}
		if (!directory8.exists()) {
			directory8.mkdir();
		}
		if (!directory9.exists()) {
			directory9.mkdir();
		}
		if (!directory10.exists()) {
			directory10.mkdir();
		}
		if (!directory11.exists()) {
			directory11.mkdir();
		}
		if (!directory12.exists()) {
			directory12.mkdir();
		}
		if (!directory13.exists()) {
			directory13.mkdir();
		}
		if (!directory14.exists()) {
			directory14.mkdir();
		}
		if (!directory15.exists()) {
			directory15.mkdir();
		}
		if (!directory16.exists()) {
			directory16.mkdir();
		}
		if (!directory17.exists()) {
			directory17.mkdir();
		}
		System.out.println("System Started on Port 9992.");
		SpringApplication.run(DhlefrisApplication.class, args);
	}
}
