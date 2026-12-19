package dev.teamuts.payment.persistence.pg.adapter;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.error.PgExternalRequestErrorCode;
import dev.teamuts.payment.domain.pg.model.PgExternalRequest;
import dev.teamuts.payment.domain.pg.port.persistence.PgExternalRequestReaderPort;
import dev.teamuts.payment.persistence.pg.mapper.PgExternalRequestConverter;
import dev.teamuts.payment.persistence.pg.repository.PgExternalRequestRepository;
import dev.teamuts.shared.domain.annotation.PersistenceAdapter;
import dev.teamuts.shared.error.exception.BusinessException;
import dev.teamuts.shared.error.exception.ErrorArguments;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@PersistenceAdapter
@RequiredArgsConstructor
public class PgExternalRequestReaderAdapter implements PgExternalRequestReaderPort {
  private final PgExternalRequestRepository pgExternalRequestRepository;
  private final PgExternalRequestConverter pgExternalRequestConverter;

  /**
   * Be careful not to lock by these parameters,<br>
   * because there may be multiple records with the same parameters.<br>
   * This could cause a deadlock because the pgRequestId is not unique, and the same pgRequestId can
   * be used for multiple requests, which can lead to gap lock or unintended lock.
   */
  @Override
  public PgExternalRequest retrieveSingleByParameters(
      String pgRequestId, ExternalPayProviderType pgProvider, Long memberId, String extOperation) {
    return pgExternalRequestRepository
        .findTopByPgRequestIdAndMemberIdAndPgProviderAndExtOperationOrderByIdDesc(
            pgRequestId, memberId, pgProvider, extOperation)
        .map(pgExternalRequestConverter::covertToDomainModel)
        .orElseThrow(() ->
            BusinessException.of(
                PgExternalRequestErrorCode.NOT_FOUND_WITH_PARAMS,
                ErrorArguments.of(pgProvider, memberId, pgRequestId, extOperation)));
  }

  @Override
  public Optional<PgExternalRequest> retrieveSingleOrNullByParameters(
      String pgRequestId,
      ExternalPayProviderType pgProvider,
      Long memberId,
      String extOperation,
      String extDetailedMessage) {
    return pgExternalRequestRepository
        .findTopByPgRequestIdAndMemberIdAndPgProviderAndExtOperationAndExtDetailedMessageOrderByIdDesc(
            pgRequestId, memberId, pgProvider, extOperation, extDetailedMessage)
        .map(pgExternalRequestConverter::covertToDomainModel);
  }
}
