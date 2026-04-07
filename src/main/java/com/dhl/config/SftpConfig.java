package com.dhl.config;

import java.io.File;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.expression.common.LiteralExpression;
import org.springframework.integration.annotation.Gateway;
import org.springframework.integration.annotation.InboundChannelAdapter;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.annotation.Poller;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.core.MessageSource;
import org.springframework.integration.file.FileNameGenerator;
import org.springframework.integration.file.filters.AcceptOnceFileListFilter;
import org.springframework.integration.file.remote.session.CachingSessionFactory;
import org.springframework.integration.file.remote.session.SessionFactory;
import org.springframework.integration.sftp.filters.SftpSimplePatternFileListFilter;
import org.springframework.integration.sftp.inbound.SftpInboundFileSynchronizer;
import org.springframework.integration.sftp.inbound.SftpInboundFileSynchronizingMessageSource;
import org.springframework.integration.sftp.outbound.SftpMessageHandler;
import org.springframework.integration.sftp.session.DefaultSftpSessionFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.MessagingException;

import org.apache.sshd.sftp.client.SftpClient.DirEntry;

@Configuration
public class SftpConfig {

	@Value("${sftp.host}")
	private String sftpHost;

	@Value("${sftp.port:4222}")
	private int sftpPort;

	@Value("${sftp.user}")
	private String sftpUser;

//    @Value("${sftp.privateKey:#{null}}")
//    private Resource sftpPrivateKey;
//    @Value("${sftp.privateKeyPassphrase:#{null}}")
//    private String sftpPrivateKeyPassphrase;
	@Value("${sftp.password}")
	private String sftpPasword;

	@Value("${sftp.remote_ias.directory.download:/out/IAS/work}")
	private String sftpRemoteIasDirectoryDownload;

	@Value("${sftp.remote_ibs.directory.download:/out/IBS/work}")
	private String sftpRemoteIbsDirectoryDownload;

	@Value("${sftp.remote_ias.directory.upload:/in/IAS/work}")
	private String sftpRemoteIasDirectoryUpload;

	@Value("${sftp.remote_ibs.directory.upload:/in/IBS/work}")
	private String sftpRemoteIbsDirectoryUpload;

	@Value("${sftp.local.directory.download:${java.io.tmpdir}/localDownload}")
	private String sftpLocalDirectoryDownload;

	@Value("${sftp.remote.directory.download.filter:*.txt}")
	private String sftpRemoteDirectoryDownloadFilter;

	@Bean
	public SessionFactory<DirEntry> sftpSessionFactory() {
		DefaultSftpSessionFactory factory = new DefaultSftpSessionFactory(true);
		factory.setHost(sftpHost);
		factory.setPort(sftpPort);
		factory.setUser(sftpUser);
//        if (sftpPrivateKey != null) {
//            factory.setPrivateKey(sftpPrivateKey);
//            factory.setPrivateKeyPassphrase(sftpPrivateKeyPassphrase);
//        } else {
		factory.setPassword(sftpPasword);
//        }
		factory.setAllowUnknownKeys(true);
		return new CachingSessionFactory<DirEntry>(factory);
	}

	@Bean
	public SftpInboundFileSynchronizer sftpInboundFileSynchronizerIas() {
		SftpInboundFileSynchronizer fileSynchronizer = new SftpInboundFileSynchronizer(sftpSessionFactory());
		fileSynchronizer.setRemoteDirectory(sftpRemoteIasDirectoryDownload);
		fileSynchronizer.setFilter(new SftpSimplePatternFileListFilter(sftpRemoteDirectoryDownloadFilter));
		fileSynchronizer.setDeleteRemoteFiles(true);
		return fileSynchronizer;
	}

	@Bean
	public SftpInboundFileSynchronizer sftpInboundFileSynchronizerIbs() {
		SftpInboundFileSynchronizer fileSynchronizer = new SftpInboundFileSynchronizer(sftpSessionFactory());
		fileSynchronizer.setRemoteDirectory(sftpRemoteIbsDirectoryDownload);
		fileSynchronizer.setFilter(new SftpSimplePatternFileListFilter(sftpRemoteDirectoryDownloadFilter));
		fileSynchronizer.setDeleteRemoteFiles(true);
		return fileSynchronizer;
	}

//    Poll Every Hour
//    To Poll every 5seconds use: "0/5 * * * * *"
//    To Poll every Hour use: "0 0 * * * *"
	@Bean
	@InboundChannelAdapter(channel = "fromSftpChannel", poller = @Poller(cron = "0/10 * * * * *"))
	public MessageSource<File> sftpMessageSourceIas() {
		SftpInboundFileSynchronizingMessageSource source = new SftpInboundFileSynchronizingMessageSource(
				sftpInboundFileSynchronizerIas());
		source.setLocalDirectory(new File(sftpLocalDirectoryDownload));
		source.setAutoCreateLocalDirectory(true);
		source.setLocalFilter(new AcceptOnceFileListFilter<File>());
		return source;
	}

	@Bean
	@InboundChannelAdapter(channel = "fromSftpChannel", poller = @Poller(cron = "0/10 * * * * *"))
	public MessageSource<File> sftpMessageSourceIbs() {
		SftpInboundFileSynchronizingMessageSource source = new SftpInboundFileSynchronizingMessageSource(
				sftpInboundFileSynchronizerIbs());
		source.setLocalDirectory(new File(sftpLocalDirectoryDownload));
		source.setAutoCreateLocalDirectory(true);
		source.setLocalFilter(new AcceptOnceFileListFilter<File>());
		return source;
	}

	@Bean
	@ServiceActivator(inputChannel = "fromSftpChannel")
	public MessageHandler resultFileHandler() {
		return new MessageHandler() {
			@Override
			public void handleMessage(Message<?> message) throws MessagingException {
				System.err.println(message.getPayload());
			}
		};
	}

	@Bean
	@ServiceActivator(inputChannel = "toSftpChannelIas")
	public MessageHandler handlerIas() {
		SftpMessageHandler handler = new SftpMessageHandler(sftpSessionFactory());
		handler.setRemoteDirectoryExpression(new LiteralExpression(sftpRemoteIasDirectoryUpload));
		handler.setFileNameGenerator(new FileNameGenerator() {

			@Override
			public String generateFileName(Message<?> message) {
				if (message.getPayload() instanceof File) {
					return ((File) message.getPayload()).getName();
				} else {
					throw new IllegalArgumentException("File expected as payload.");
				}
			}

		});
		return handler;
	}

	@MessagingGateway
	public interface UploadGatewayIas {

		@Gateway(requestChannel = "toSftpChannelIas")
		void upload(File file);

	}

	@Bean
	@ServiceActivator(inputChannel = "toSftpChannelIbs")
	public MessageHandler handleribs() {
		SftpMessageHandler handler = new SftpMessageHandler(sftpSessionFactory());
		handler.setRemoteDirectoryExpression(new LiteralExpression(sftpRemoteIbsDirectoryUpload));
		handler.setFileNameGenerator(new FileNameGenerator() {

			@Override
			public String generateFileName(Message<?> message) {
				if (message.getPayload() instanceof File) {
					return ((File) message.getPayload()).getName();
				} else {
					throw new IllegalArgumentException("File expected as payload.");
				}
			}

		});
		return handler;
	}

	@MessagingGateway
	public interface UploadGatewayIbs {

		@Gateway(requestChannel = "toSftpChannelIbs")
		void upload(File file);

	}

}
