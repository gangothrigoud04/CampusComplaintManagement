package com.campus.complaints;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class UtcTimeConfigurationTest {

    @Autowired
    private ObjectMapper objectMapper;

    record TimestampPayload(LocalDateTime value) {
    }

    @Test
    void jvmDefaultTimeZoneIsUtc() {
        assertThat(TimeZone.getDefault().getRawOffset()).isZero();
    }

    @Test
    void jacksonSerializesLocalDateTimeAsUtcIsoWithTrailingZ() throws Exception {
        LocalDateTime utc = LocalDateTime.of(2026, 12, 26, 9, 3, 36);
        String json = objectMapper.writeValueAsString(new TimestampPayload(utc));

        assertThat(json).isEqualTo("{\"value\":\"2026-12-26T09:03:36Z\"}");
    }

    @Test
    void jacksonDeserializesUtcOffsetAndNaiveTimestampsToUtcLocalDateTime() throws Exception {
        LocalDateTime expected = LocalDateTime.of(2026, 12, 26, 9, 3, 36);

        assertThat(objectMapper.readValue("{\"value\":\"2026-12-26T09:03:36Z\"}", TimestampPayload.class).value())
                .isEqualTo(expected);
        assertThat(objectMapper.readValue("{\"value\":\"2026-12-26T14:33:36+05:30\"}", TimestampPayload.class).value())
                .isEqualTo(expected);
        assertThat(objectMapper.readValue("{\"value\":\"2026-12-26T09:03:36\"}", TimestampPayload.class).value())
                .isEqualTo(expected);
        assertThat(objectMapper.readValue("{\"value\":null}", TimestampPayload.class).value())
                .isNull();
    }

    @Test
    void formatIstDisplayConvertsUtcWithoutDoubleShiftAndHandlesNull() {
        assertThat(UtcTimeConfiguration.formatIstDisplay(null)).isEmpty();
        assertThat(UtcTimeConfiguration.formatIstDisplay(LocalDateTime.of(2026, 12, 26, 9, 3, 36)))
                .isEqualTo("2026-12-26 14:33:36 IST");
        // Crosses midnight boundary into next IST day
        assertThat(UtcTimeConfiguration.formatIstDisplay(LocalDateTime.of(2026, 12, 31, 20, 0, 0)))
                .isEqualTo("2027-01-01 01:30:00 IST");
    }

    @Test
    void complaintAndHistoryTimestampsAlignWithUtcNow() {
        User reporter = new User("UTC Reporter", "utc-reporter@test.invalid", UserRole.STUDENT, null);
        ComplaintCategory category = new ComplaintCategory("UTC Cat", "Test");
        CampusLocation location = new CampusLocation("UTC Block", null, null);

        LocalDateTime before = LocalDateTime.now(ZoneOffset.UTC);
        Complaint complaint = new Complaint(
                reporter, category, location, null,
                "UTC test", "Verifying UTC timestamps", "CMP-UTC-TEST",
                ComplaintPriority.URGENT, null, 4);
        ComplaintStatusHistory history = new ComplaintStatusHistory(
                complaint, reporter, null, ComplaintStatus.SUBMITTED, "Submitted");
        LocalDateTime after = LocalDateTime.now(ZoneOffset.UTC);

        assertThat(complaint.getCreatedAt()).isBetween(before, after);
        assertThat(history.getChangedAt()).isBetween(before, after);
        assertThat(Duration.between(complaint.getCreatedAt(), complaint.getResolutionDeadlineAt()))
                .isEqualTo(Duration.ofHours(4));
    }
}

