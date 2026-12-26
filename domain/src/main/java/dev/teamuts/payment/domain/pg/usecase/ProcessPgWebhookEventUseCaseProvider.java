package dev.teamuts.payment.domain.pg.usecase;

import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.shared.utils.provider.Provider;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ProcessPgWebhookEventUseCaseProvider
    extends Provider<PgRequestType, ProcessPgWebhookEventUseCase> {
  protected ProcessPgWebhookEventUseCaseProvider(List<ProcessPgWebhookEventUseCase> usecases) {
    super(usecases);
  }
}
