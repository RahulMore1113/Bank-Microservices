
package com.rahul.cards.audit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component("auditAwareImpl")
public class AuditAwareImpl implements AuditorAware<String> {

    private static final String AUDITOR = "CARDS_MS";

    @Override
    public Optional<String> getCurrentAuditor() {

        log.debug("Resolving current auditor for Cards microservice");

        Optional<String> auditor = Optional.of(AUDITOR);

        log.debug("Current auditor resolved successfully: {}", AUDITOR);

        return auditor;

    }

}
