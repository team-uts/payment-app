package dev.teamuts.payment.domain.pg.facade;

import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.shared.utils.provider.Provider;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PgWebhookEventProcessorProvider
    extends Provider<PgRequestType, AbstractPgWebhookEventProcessor> {

  protected PgWebhookEventProcessorProvider(List<AbstractPgWebhookEventProcessor> services) {
    super(services);
  }
}
