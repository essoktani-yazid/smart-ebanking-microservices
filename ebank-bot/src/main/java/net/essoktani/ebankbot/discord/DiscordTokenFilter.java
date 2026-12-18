package net.essoktani.ebankbot.discord;

import org.springframework.boot.autoconfigure.AutoConfigurationImportFilter;
import org.springframework.boot.autoconfigure.AutoConfigurationMetadata;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

public class DiscordTokenFilter implements AutoConfigurationImportFilter, EnvironmentAware {
    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public boolean[] match(String[] configurations, AutoConfigurationMetadata metadata) {
        boolean enabled = StringUtils.hasText(environment.getProperty("discord.token"));
        boolean[] matches = new boolean[configurations.length];
        for (int index = 0; index < configurations.length; index++) {
            String name = configurations[index];
            matches[index] = enabled || name == null || !name.startsWith("com.zgamelogic.discord.components.");
        }
        return matches;
    }
}
