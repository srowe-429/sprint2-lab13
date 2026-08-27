package com.neueda.leap.merchantportal;

public class PayoutApprovalService {

    private PayoutRepository payoutRepository;

    public PayoutApprovalService(PayoutRepository payoutRepository) {
        this.payoutRepository = payoutRepository;
    }

    public void approve(Long payoutId, Long approvingUserId) {
        PayoutRequest payout = payoutRepository.findById(payoutId)
                .orElseThrow(() -> new RuntimeException("Payout not found"));

        // Enforce separation of duties: the requester must not be able to approve their own payout
        if (payout.getRequestedByUserId().equals(approvingUserId)) {
            throw new IllegalStateException("A payout cannot be approved by the user who requested it");
        }

        // Only allow approval from a valid state to prevent re-approval/replay of already-decided payouts
        if (!"PENDING".equals(payout.getApprovalStatus())) {
            throw new IllegalStateException("Payout is not in a state that can be approved: " + payout.getApprovalStatus());
        }

        payout.setApprovalStatus("APPROVED");
        payout.setApprovedByUserId(approvingUserId);
        payoutRepository.save(payout);
    }
}
