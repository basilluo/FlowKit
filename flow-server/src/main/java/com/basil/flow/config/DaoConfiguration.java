package com.basil.flow.config;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
/**
 * @author dahei
 */
@Configuration
@EnableTransactionManagement
public class DaoConfiguration {

    @Primary
    @Bean(name="dataSource")
    @ConfigurationProperties("spring.datasource.druid")
    public DataSource dataSourceOne() {
        DruidDataSource dataSource = DruidDataSourceBuilder.create().build();
        //连接失效后移除
        dataSource.setRemoveAbandoned(Boolean.TRUE);
        //开启移除连接时的记录
        dataSource.setLogAbandoned(Boolean.TRUE);
        //设置移除连接的超时时间，超过1800秒移除链接
        dataSource.setRemoveAbandonedTimeout(1800);
        //检测链接
        dataSource.setValidationQuery("SELECT 1");
        dataSource.setValidationQueryTimeout(2000);
        dataSource.setTestWhileIdle(Boolean.TRUE);
        dataSource.setTestOnBorrow(Boolean.FALSE);
        dataSource.setTestOnReturn(Boolean.FALSE);
        return dataSource;
    }

    @Bean("transactionManager")
    @Primary
    public DataSourceTransactionManager dataSourceTransactionManager() {
        DataSourceTransactionManager dataSourceTransactionManager = new DataSourceTransactionManager(dataSourceOne());
        //提交失败时回滚
        dataSourceTransactionManager.setRollbackOnCommitFailure(Boolean.TRUE);
        return dataSourceTransactionManager;
    }

}
