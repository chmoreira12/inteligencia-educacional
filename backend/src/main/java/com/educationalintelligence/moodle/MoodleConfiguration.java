package com.educationalintelligence.moodle;

import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

@Configuration(proxyBeanMethods = false)
class MoodleConfiguration {
    @Bean
    @Profile("moodle-fixture & !demo & !moodle-pilot")
    MoodleDataSource fixtureSource() { return MoodleDataSource.fixture(); }

    @Bean
    @Profile("moodle-pilot")
    MoodleDataSource pilotSource(Environment env) {
        if (!env.getProperty("MOODLE_PILOT_APPROVED", Boolean.class, false)
                || env.acceptsProfiles(Profiles.of("demo", "moodle-fixture"))
                || !env.acceptsProfiles(Profiles.of("local-ai"))
                || !"127.0.0.1".equals(env.getProperty("server.address"))
                || !"http://127.0.0.1:11434".equals(env.getProperty("spring.ai.ollama.base-url"))
                || !"qwen3:4b".equals(env.getProperty("spring.ai.ollama.chat.model"))) {
            throw new IllegalStateException("Homologação exige aprovação explícita, perfis moodle-pilot,local-ai, Qwen3 4B e serviços em loopback");
        }
        var source = new MoodlePilotDatabase(
                env.getRequiredProperty("MOODLE_DB_NAME"), env.getRequiredProperty("MOODLE_DB_USER"),
                env.getRequiredProperty("MOODLE_DB_PASSWORD"), env.getProperty("MOODLE_DB_PREFIX", "mdl_"),
                env.getProperty("MOODLE_DB_PORT", Integer.class, 3306), env.getProperty("MOODLE_DB_SSL_MODE", "REQUIRED"));
        // Fail closed if the approved read-only schema is not accessible.
        new MoodleCatalogTool(source).execute(new MoodleCatalogTool.Request());
        return source;
    }
}
