package workerdesk;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("workerdesk")
public record WorkerDeskSettings(
        boolean sampleWorkers) { }
