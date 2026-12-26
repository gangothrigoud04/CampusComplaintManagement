package com.campus.complaints;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for SlaAssessment.assess(Complaint, LocalDateTime).
 *
 * Covered states: ON_TRACK, DUE_SOON, OVERDUE, IN_PROGRESS countdown,
 * RESOLVED_WITHIN_SLA (frozen timer), RESOLVED_AFTER_SLA (frozen seconds),
 * and status-enum independence.
 */
class SlaAssessmentTest {

    private static final int SLA_HOURS = 24;

    // ------------------------------------------------------------------
    // 1. ON_TRACK
    // ------------------------------------------------------------------

    @Test
    void onTrack_whenBeforeDueSoonWindow() {
        Complaint c = complaint();
        LocalDateTime now = c.getSlaDueSoonAt().minusSeconds(1);

        SlaAssessment a = SlaAssessment.assess(c, now);

        assertThat(a.status()).isEqualTo(SlaStatus.ON_TRACK);
        assertThat(a.secondsUntilDeadline()).isPositive();
    }

    // ------------------------------------------------------------------
    // 2. DUE_SOON
    // ------------------------------------------------------------------

    @Test
    void dueSoon_exactlyAtDueSoonBoundary() {
        Complaint c = complaint();
        LocalDateTime now = c.getSlaDueSoonAt();

        SlaAssessment a = SlaAssessment.assess(c, now);

        assertThat(a.status()).isEqualTo(SlaStatus.DUE_SOON);
        assertThat(a.secondsUntilDeadline()).isPositive();
    }

    @Test
    void dueSoon_oneSecondBeforeDeadline() {
        Complaint c = complaint();
        LocalDateTime now = c.getResolutionDeadlineAt().minusSeconds(1);

        SlaAssessment a = SlaAssessment.assess(c, now);

        assertThat(a.status()).isEqualTo(SlaStatus.DUE_SOON);
        assertThat(a.secondsUntilDeadline()).isEqualTo(1L);
    }

    // ------------------------------------------------------------------
    // 3. OVERDUE
    // ------------------------------------------------------------------

    @Test
    void overdue_exactlyAtDeadline() {
        Complaint c = complaint();
        LocalDateTime now = c.getResolutionDeadlineAt();

        SlaAssessment a = SlaAssessment.assess(c, now);

        assertThat(a.status()).isEqualTo(SlaStatus.OVERDUE);
        assertThat(a.secondsUntilDeadline()).isZero();
    }

    @Test
    void overdue_secondsUntilDeadlineIsNegative_whenPastDeadline() {
        Complaint c = complaint();
        LocalDateTime now = c.getResolutionDeadlineAt().plusHours(3);

        SlaAssessment a = SlaAssessment.assess(c, now);

        assertThat(a.status()).isEqualTo(SlaStatus.OVERDUE);
        assertThat(a.secondsUntilDeadline()).isEqualTo(-3 * 3600L);
    }

    // ------------------------------------------------------------------
    // 4. IN_PROGRESS: countdown continues while unresolved
    // ------------------------------------------------------------------

    @Test
    void inProgress_countdownDecreasesAsNowAdvances() {
        Complaint c = complaint();
        c.updateStatus(ComplaintStatus.IN_PROGRESS);

        LocalDateTime t1 = c.getResolutionDeadlineAt().minusHours(6);
        LocalDateTime t2 = c.getResolutionDeadlineAt().minusHours(3);

        long seconds1 = SlaAssessment.assess(c, t1).secondsUntilDeadline();
        long seconds2 = SlaAssessment.assess(c, t2).secondsUntilDeadline();

        assertThat(seconds1).isEqualTo(6 * 3600L);
        assertThat(seconds2).isEqualTo(3 * 3600L);
        assertThat(seconds1).isGreaterThan(seconds2);
    }

    // ------------------------------------------------------------------
    // 5. RESOLVED_WITHIN_SLA - timer frozen at resolution time
    // ------------------------------------------------------------------

    @Test
    void resolvedWithinSla_frozenAtResolutionTime_notAtNow() {
        Complaint c = complaint();
        // Resolved 2 hours before the deadline
        c.recordResolution(c.getResolutionDeadlineAt().minusHours(2));

        // Assess days later - seconds must still be 2 h = 7200 s
        SlaAssessment a = SlaAssessment.assess(c, c.getResolutionDeadlineAt().plusDays(10));

        assertThat(a.status()).isEqualTo(SlaStatus.RESOLVED_WITHIN_SLA);
        assertThat(a.secondsUntilDeadline()).isEqualTo(2 * 3600L);
    }

    @Test
    void resolvedWithinSla_exactlyAtDeadline_zeroSeconds() {
        Complaint c = complaint();
        c.recordResolution(c.getResolutionDeadlineAt());

        SlaAssessment a = SlaAssessment.assess(c, c.getResolutionDeadlineAt().plusDays(1));

        assertThat(a.status()).isEqualTo(SlaStatus.RESOLVED_WITHIN_SLA);
        assertThat(a.secondsUntilDeadline()).isZero();
    }

    // ------------------------------------------------------------------
    // 6. RESOLVED_AFTER_SLA - frozen negative seconds
    // ------------------------------------------------------------------

    @Test
    void resolvedAfterSla_frozenNegativeSecondsReflectLateness() {
        Complaint c = complaint();
        // Resolved 3 hours after the deadline
        c.recordResolution(c.getResolutionDeadlineAt().plusHours(3));

        SlaAssessment a = SlaAssessment.assess(c, c.getResolutionDeadlineAt().plusDays(30));

        assertThat(a.status()).isEqualTo(SlaStatus.RESOLVED_AFTER_SLA);
        // frozen = deadline - resolvedAt = -3 h = -10800 s
        assertThat(a.secondsUntilDeadline()).isEqualTo(-3 * 3600L);
    }

    // ------------------------------------------------------------------
    // 7. Status-enum independence
    // ------------------------------------------------------------------

    @Test
    void slaIsOverdue_evenWhenStatusIsInProgress() {
        Complaint c = complaint();
        c.updateStatus(ComplaintStatus.IN_PROGRESS);
        // resolvedAt is null; now is past the deadline
        LocalDateTime now = c.getResolutionDeadlineAt().plusHours(1);

        SlaAssessment a = SlaAssessment.assess(c, now);

        assertThat(a.status()).isEqualTo(SlaStatus.OVERDUE);
    }

    @Test
    void slaIsResolvedWithinSla_whenResolvedAtSet_regardlessOfCurrentTime() {
        Complaint c = complaint();
        c.recordResolution(c.getSlaDueSoonAt()); // resolved early

        SlaAssessment a = SlaAssessment.assess(c, c.getResolutionDeadlineAt().plusYears(1));

        assertThat(a.status()).isEqualTo(SlaStatus.RESOLVED_WITHIN_SLA);
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    private static Complaint complaint() {
        User reporter = new User("Test Reporter", "reporter@test.invalid", UserRole.STUDENT, null);
        return new Complaint(
                reporter,
                new ComplaintCategory("Network / Wi-Fi", "Network issues"),
                new CampusLocation("Main Block", "Room 101", null),
                null,
                "Test SLA Complaint",
                "Assessing SLA assessment logic.",
                "CMP-SLA-UNIT-TEST",
                ComplaintPriority.HIGH,
                null,
                SLA_HOURS);
    }
}
