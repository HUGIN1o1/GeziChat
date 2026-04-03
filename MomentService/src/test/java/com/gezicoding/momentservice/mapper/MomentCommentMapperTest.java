package com.gezicoding.momentservice.mapper;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * MomentCommentMapper 自定义 SQL 测试（需本地 MySQL 可连）
 */
@SpringBootTest
class MomentCommentMapperTest {

    @Autowired
    private MomentCommentMapper momentCommentMapper;

    @Test
    void countByMomentId() {
        Long count = momentCommentMapper.countByMomentId(1L);
        // Assertions.assertNotNull(count);
        // Assertions.assertTrue(count >= 0);
    }
}
