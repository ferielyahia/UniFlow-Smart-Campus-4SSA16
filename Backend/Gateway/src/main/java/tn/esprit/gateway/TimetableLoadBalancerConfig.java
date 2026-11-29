package tn.esprit.gateway;

import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

// Aucune annotation sur la classe : la regle reste limitee a timetable-service
public class TimetableLoadBalancerConfig {

    // Le poids est lu dans la metadonnee Eureka "weight" de chaque instance
    @Bean
    public ServiceInstanceListSupplier timetableInstanceListSupplier(ConfigurableApplicationContext context) {
        return ServiceInstanceListSupplier.builder()
                .withDiscoveryClient()
                .withCaching()
                .withWeighted()
                .build(context);
    }
}
