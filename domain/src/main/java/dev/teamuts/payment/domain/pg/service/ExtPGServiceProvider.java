package dev.teamuts.payment.domain.pg.service;

import dev.teamuts.payment.domain.pg.constant.ExternalProviderType;
import dev.teamuts.payment.domain.pg.port.infra.ExternalPgServicePort;
import dev.teamuts.shared.utils.provider.Provider;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ExtPGServiceProvider extends Provider<ExternalProviderType, ExternalPgServicePort> {
  protected ExtPGServiceProvider(List<ExternalPgServicePort> services) {
    super(services);
  }
}
