package com.example.textileMultiModalAgent.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pgvector")
public record PgVectorProperties(String host, int port,
                                 String database, String user,
                                 String password, String table,
                                 int dimension, boolean rebuildOnStartup) {
}
