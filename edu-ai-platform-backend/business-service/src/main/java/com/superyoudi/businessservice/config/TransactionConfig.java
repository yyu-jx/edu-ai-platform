package com.superyoudi.businessservice.config;

import org.neo4j.driver.Driver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.neo4j.core.transaction.Neo4jTransactionManager;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * 事务管理器配置：
 * 1. 让 @Transactional 默认走 MySQL（MyBatis）事务管理器，而不是 Spring Data Neo4j 的 Neo4jTransactionManager。
 *    否则业务方法加 @Transactional 后，Neo4j 未启动时会抛 "Could not open a new Neo4j session"，
 *    导致学生保存答案 / 提交作业 / 教师改题等纯 MySQL 操作全部 500。
 * 2. Spring Data Neo4j 的自动配置在检测到已有 TransactionManager bean 时会跳过创建 Neo4jTransactionManager，
 *    导致 Neo4jTemplate 事务模板为 null（运行时报 NPE）。这里显式补一个，保证知识图谱仓库/Neo4jTemplate 仍可用。
 */
@Configuration
public class TransactionConfig {

    @Bean
    @Primary
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    public Neo4jTransactionManager neo4jTransactionManager(Driver driver) {
        return new Neo4jTransactionManager(driver);
    }
}
