package com.campaignflow;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test khung. Bật lại ở mùa 2 khi có Testcontainers (Postgres + Kafka thật trong Docker),
 * để test không phụ thuộc máy ai đang chạy gì.
 */
@Disabled("bật ở mùa 2 cùng Testcontainers")
@SpringBootTest
class CampaignflowApplicationTests {

    @Test
    void contextLoads() {
    }
}
