package fr.iot.stationmeteo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declaration explicite des beans de l'application (etape 1).
 */
@Configuration
public class StationConfig {

    private static final Logger log = LoggerFactory.getLogger(StationConfig.class);

    @Bean
    public StationInfo stationInfo(@Value("${station.nom}") String nom,
                                   @Value("${station.version}") String version,
                                   @Value("${station.message}") String message) {
        log.info("Bean StationInfo cree : {} v{}", nom, version);
        return new StationInfo(nom, version, message);
    }

    @Bean
    public HorlogeService horlogeService() {
        log.info("Bean HorlogeService cree");
        return new HorlogeService();
    }
}
