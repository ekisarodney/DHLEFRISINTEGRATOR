package com.dhl.config;

import static com.dhl.config.Constants.CompanyfileTypeFilterRegex;
import static com.dhl.config.Constants.SystemPathtoInstallation;

import java.io.File;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.Pollers;
import org.springframework.integration.dsl.SourcePollingChannelAdapterSpec;
import org.springframework.integration.file.FileReadingMessageSource;
import org.springframework.integration.file.filters.CompositeFileListFilter;
import org.springframework.integration.file.filters.RegexPatternFileListFilter;

import com.dhl.service.FileProcessor;
import com.dhl.service.Transformer;

@Configuration
public class IntegrationConfig {

	@Autowired
	private Transformer transformer;

	@Autowired
	private FileProcessor fileprocessor;

	@Bean
	public IntegrationFlow integrationFlow() {
		return IntegrationFlow.from(fileReader(), (SourcePollingChannelAdapterSpec t) -> {
			t.poller(Pollers.fixedDelay(5000));
		}).transform(transformer, "transform").handle(fileprocessor, "process").get();
	}

	@Bean
	public FileReadingMessageSource fileReader() {
		FileReadingMessageSource source = new FileReadingMessageSource();
		String desktopPath = SystemPathtoInstallation + "/input";
		source.setDirectory(new File(desktopPath.replace("\\", "/")));
		CompositeFileListFilter<File> compositeFileListFilter = new CompositeFileListFilter<File>();
		compositeFileListFilter.addFilter(new RegexPatternFileListFilter(CompanyfileTypeFilterRegex));
		source.setFilter(compositeFileListFilter);
		return source;
	}
}
