package org.example.rest.loyalty;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.security.user.AppUser;
import org.example.rest.security.user.UserRepository;
import org.example.rest.security.user.UserStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoyaltyServiceImpl implements LoyaltyService {

    private static final Logger log = LoggerFactory.getLogger(LoyaltyServiceImpl.class);

    private static final long BASE_POINTS     = 20L;
    private static final long GROUP_POINTS    = 30L;
    private static final int  GROUP_THRESHOLD = 3;

    private final LoyaltyAccountRepository accountRepository;
    private final LoyaltyTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void awardBookingPoints(Long userId, Long bookingId, int numberOfGuests) {

        AppUser user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            log.warn("Cannot award points — user id={} not found", userId);
            return;
        }
        if (user.getStatus() == UserStatus.SUSPENDED) {
            log.info("Skipping loyalty points for suspended user id={}", userId);
            return;
        }

        if (transactionRepository.existsByUserIdAndRelatedIdAndRewardType(
                userId, bookingId, LoyaltyRewardType.BOOKING_CONFIRMED)) {
            log.warn("Points already awarded for bookingId={}, userId={} — skipping", bookingId, userId);
            return;
        }

        long points = numberOfGuests >= GROUP_THRESHOLD ? GROUP_POINTS : BASE_POINTS;
        LoyaltyRewardType rewardType = LoyaltyRewardType.BOOKING_CONFIRMED;
        String note = numberOfGuests >= GROUP_THRESHOLD
                ? "Group booking confirmed (" + numberOfGuests + " guests) — bonus points!"
                : "Booking confirmed — standard points awarded";

        LoyaltyAccount account = accountRepository.findByUserId(userId)
                .orElseGet(() -> {
                    log.info("Creating new loyalty account for userId={}", userId);
                    return accountRepository.save(LoyaltyAccount.builder()
                            .userId(userId)
                            .build());
                });

        account.addPoints(points);
        accountRepository.save(account);

        transactionRepository.save(LoyaltyTransaction.builder()
                .userId(userId)
                .points(points)
                .type(LoyaltyTransactionType.EARN)
                .rewardType(rewardType)
                .relatedId(bookingId)
                .note(note)
                .balanceAfter(account.getPointsBalance())
                .build());

        log.info("Awarded {} points to userId={} for bookingId={}. New balance={}, tier={}",
                points, userId, bookingId, account.getPointsBalance(), account.getTier());
    }

    @Override
    public LoyaltyResponseDto.AccountView getAccount(Long userId) {
        LoyaltyAccount account = accountRepository.findByUserId(userId)
                .orElseGet(() -> LoyaltyAccount.builder()
                        .userId(userId)
                        .pointsBalance(0L)
                        .lifetimePoints(0L)
                        .tier(LoyaltyTier.NONE)
                        .status(LoyaltyStatus.ACTIVE)
                        .build());

        return LoyaltyResponseDto.AccountView.builder()
                .pointsBalance(account.getPointsBalance())
                .lifetimePoints(account.getLifetimePoints())
                .tier(account.getTier())
                .tierDisplayName(account.getTier().getDisplayName())
                .pointsToNextTier(calculatePointsToNextTier(account.getLifetimePoints()))
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .build();
    }

    @Override
    public PagedResponse<LoyaltyResponseDto.TransactionView> getTransactions(Long userId, Pageable pageable) {
        Page<LoyaltyTransaction> page = transactionRepository
                .findByUserIdOrderByCreatedAtDesc(userId, pageable);

        return new PagedResponse<>(
                page.map(t -> LoyaltyResponseDto.TransactionView.builder()
                        .points(t.getPoints())
                        .type(t.getType())
                        .rewardType(t.getRewardType())
                        .rewardDescription(t.getRewardType().getDescription())
                        .balanceAfter(t.getBalanceAfter())
                        .note(t.getNote())
                        .createdAt(t.getCreatedAt())
                        .build()).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }


    private long calculatePointsToNextTier(long lifetimePoints) {
        if (lifetimePoints < 100)  return 100  - lifetimePoints;
        if (lifetimePoints < 500)  return 500  - lifetimePoints;
        if (lifetimePoints < 1000) return 1000 - lifetimePoints;
        if (lifetimePoints < 5000) return 5000 - lifetimePoints;
        return 0;
    }
}