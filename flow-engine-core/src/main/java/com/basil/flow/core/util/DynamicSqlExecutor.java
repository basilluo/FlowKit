package com.basil.flow.core.util;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 动态SQL执行工具类
 * 用于执行工作流参数定义中的SQL语句
 */
@Slf4j
@Component
public class DynamicSqlExecutor {

    private static final Pattern PARAM_PATTERN = Pattern.compile("\\$\\{(\\w+)}");

    @Resource
    private JdbcTemplate jdbcTemplate;

    /**
     * 执行SQL并返回单值结果
     *
     * @param sqlTemplate SQL模板，支持 ${paramName} 占位符
     * @param params      参数映射
     * @return 单值结果，无结果返回null
     */
    public Object executeForSingleValue(String sqlTemplate, Map<String, Object> params) {
        try {
            String parsedSql = parseSql(sqlTemplate, params);
            log.debug("执行动态SQL: {}", parsedSql);

            List<Map<String, Object>> results = jdbcTemplate.queryForList(parsedSql);
            if (results.isEmpty()) {
                return null;
            }
            Map<String, Object> firstRow = results.get(0);
            if (firstRow.isEmpty()) {
                return null;
            }
            return firstRow.values().iterator().next();
        } catch (Exception e) {
            log.error("执行动态SQL失败: sqlTemplate={}, params={}", sqlTemplate, params, e);
            throw new RuntimeException("动态SQL执行失败: " + e.getMessage(), e);
        }
    }

    /**
     * 执行SQL并返回列表结果
     *
     * @param sqlTemplate SQL模板
     * @param params      参数映射
     * @return 结果列表
     */
    public List<Object> executeForList(String sqlTemplate, Map<String, Object> params) {
        try {
            String parsedSql = parseSql(sqlTemplate, params);
            log.debug("执行动态SQL: {}", parsedSql);

            List<Map<String, Object>> results = jdbcTemplate.queryForList(parsedSql);
            List<Object> list = new ArrayList<>();
            for (Map<String, Object> row : results) {
                if (!row.isEmpty()) {
                    list.add(row.values().iterator().next());
                }
            }
            return list;
        } catch (Exception e) {
            log.error("执行动态SQL失败: sqlTemplate={}, params={}", sqlTemplate, params, e);
            throw new RuntimeException("动态SQL执行失败: " + e.getMessage(), e);
        }
    }

    /**
     * 解析SQL模板，替换占位符
     * 注意：此处直接替换值，生产环境应使用预编译防止SQL注入
     * 由于SQL是管理员预定义的，且参数来自系统内部，风险可控
     *
     * @param sqlTemplate SQL模板
     * @param params      参数映射
     * @return 解析后的SQL
     */
    private String parseSql(String sqlTemplate, Map<String, Object> params) {
        if (StrUtil.isEmpty(sqlTemplate)) {
            return sqlTemplate;
        }
        if (params == null || params.isEmpty()) {
            return sqlTemplate;
        }

        StringBuffer result = new StringBuffer();
        Matcher matcher = PARAM_PATTERN.matcher(sqlTemplate);

        while (matcher.find()) {
            String paramName = matcher.group(1);
            Object value = params.get(paramName);
            String replacement = formatValue(value);
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * 格式化值为SQL字面量
     */
    private String formatValue(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof Number) {
            return value.toString();
        }
        if (value instanceof Boolean) {
            return (Boolean) value ? "1" : "0";
        }
        // 字符串类型需要转义单引号
        String strValue = value.toString();
        return "'" + strValue.replace("'", "''") + "'";
    }

    /**
     * 检查SQL模板是否有效
     */
    public boolean isValidSql(String sqlTemplate) {
        if (StrUtil.isEmpty(sqlTemplate)) {
            return false;
        }
        String trimmed = sqlTemplate.trim().toLowerCase();
        return trimmed.startsWith("select");
    }

    /**
     * 提取SQL模板中的参数名列表
     *
     * @param sqlTemplate SQL模板
     * @return 参数名列表
     */
    public List<String> extractParamNames(String sqlTemplate) {
        List<String> paramNames = new ArrayList<>();
        if (StrUtil.isEmpty(sqlTemplate)) {
            return paramNames;
        }

        Matcher matcher = PARAM_PATTERN.matcher(sqlTemplate);
        while (matcher.find()) {
            String paramName = matcher.group(1);
            if (!paramNames.contains(paramName)) {
                paramNames.add(paramName);
            }
        }
        return paramNames;
    }
}
