package com.basil.flow.core.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.basil.flow.api.dto.ParamBaseDTO;
import com.basil.flow.api.param.BusinessWorkflowParamBase;
import com.basil.flow.common.enums.*;
import com.basil.flow.common.enums.*;
import com.basil.flow.model.po.WorkflowConditionGroupPO;
import com.basil.flow.model.po.WorkflowConditionItemPO;
import com.basil.flow.service.WorkflowConditionGroupService;
import com.basil.flow.service.WorkflowConditionItemService;
import com.basil.flow.service.WorkflowParameterDefinitionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 条件解析评估工具类
 * 负责条件的递归解析和对比
 */
@Slf4j
@Component
public class ConditionEvaluator {

    @Resource
    private WorkflowConditionGroupService conditionGroupService;

    @Resource
    private WorkflowConditionItemService conditionItemService;

    @Resource
    private WorkflowParameterDefinitionService parameterDefinitionService;

    /**
     * 条件评估上下文
     */
    public static class ConditionContext {
        private String businessCode;
        private String businessType;
        private String workflowInstanceCode;
        private String submitterCode;
        private String submitterName;
        private String submitterDeptCode;
        private String bizOrganizationCode;
        private String submitterPositionCode;
        private String currentUserCode;
        private String businessSnapshot;
        private Map<String, Object> parameterCache = new HashMap<>();

        public String getBusinessCode() { return businessCode; }
        public void setBusinessCode(String businessCode) { this.businessCode = businessCode; }
        public String getBusinessType() { return businessType; }
        public void setBusinessType(String businessType) { this.businessType = businessType; }
        public String getWorkflowInstanceCode() { return workflowInstanceCode; }
        public void setWorkflowInstanceCode(String workflowInstanceCode) { this.workflowInstanceCode = workflowInstanceCode; }
        public String getSubmitterCode() { return submitterCode; }
        public void setSubmitterCode(String submitterCode) { this.submitterCode = submitterCode; }
        public String getSubmitterName() { return submitterName; }
        public void setSubmitterName(String submitterName) { this.submitterName = submitterName; }
        public String getSubmitterDeptCode() { return submitterDeptCode; }
        public void setSubmitterDeptCode(String submitterDeptCode) { this.submitterDeptCode = submitterDeptCode; }
        public String getBizOrganizationCode() { return bizOrganizationCode; }
        public void setBizOrganizationCode(String bizOrganizationCode) { this.bizOrganizationCode = bizOrganizationCode; }
        public String getSubmitterPositionCode() { return submitterPositionCode; }
        public void setSubmitterPositionCode(String submitterPositionCode) { this.submitterPositionCode = submitterPositionCode; }
        public String getCurrentUserCode() { return currentUserCode; }
        public void setCurrentUserCode(String currentUserCode) { this.currentUserCode = currentUserCode; }
        public String getBusinessSnapshot() { return businessSnapshot; }
        public void setBusinessSnapshot(String businessSnapshot) {
            this.businessSnapshot = businessSnapshot;
        }
        public Map<String, Object> getParameterCache() { return parameterCache; }
    }

    /**
     * 评估节点关联的条件组
     *
     * @param nodeCode 节点编码
     * @param context  评估上下文
     * @return 条件是否满足
     */
    public boolean evaluateNodeCondition(String nodeCode, ConditionContext context) {
        List<WorkflowConditionGroupPO> groups = conditionGroupService
                .getTopGroupsByNodeCode(nodeCode);

        if (CollUtil.isEmpty(groups)) {
            log.debug("节点无关联条件组，默认通过: nodeCode={}", nodeCode);
            return true;
        }

        for (WorkflowConditionGroupPO group : groups) {
            if (evaluateGroup(group, context)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 评估连线关联的条件组
     *
     * @param transitionId 连线ID
     * @param context      评估上下文
     * @return 条件是否满足
     */
    public boolean evaluateTransitionCondition(Long transitionId, ConditionContext context) {
        List<WorkflowConditionGroupPO> groups = conditionGroupService
                .getTopGroupsByTransitionId(transitionId);

        if (CollUtil.isEmpty(groups)) {
            log.debug("连线无关联条件组，默认通过: transitionId={}", transitionId);
            return true;
        }

        for (WorkflowConditionGroupPO group : groups) {
            if (evaluateGroup(group, context)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 评估条件组（递归处理嵌套）
     *
     * @param group   条件组
     * @param context 评估上下文
     * @return 条件是否满足
     */
    public boolean evaluateGroup(WorkflowConditionGroupPO group, ConditionContext context) {
        if (group == null || !Boolean.TRUE.equals(group.getEnabled())) {
            return true;
        }

        String groupCode = group.getGroupCode();
        log.debug("评估条件组: groupCode={}, logicType={}", groupCode, group.getLogicType());

        ConditionLogicTypeEnum logicType = ConditionLogicTypeEnum.fromCode(group.getLogicType());

        // 获取子条件组
        List<WorkflowConditionGroupPO> childGroups = conditionGroupService
                .getChildGroupsByParentCode(groupCode);

        // 获取条件项（groupCode需要转为Long）
        List<WorkflowConditionItemPO> items = conditionItemService
                .getEnabledItemsByGroupCode(groupCode);

        // 收集所有评估结果
        List<Boolean> results = new ArrayList<>();

        // 评估子条件组
        for (WorkflowConditionGroupPO childGroup : childGroups) {
            boolean childResult = evaluateGroup(childGroup, context);
            results.add(childResult);
        }

        // 评估条件项
        for (WorkflowConditionItemPO item : items) {
            boolean itemResult = evaluateItem(item, context);
            results.add(itemResult);
        }

        if (results.isEmpty()) {
            return true;
        }

        // 根据逻辑类型组合结果
        return combineResults(results, logicType);
    }

    /**
     * 评估单个条件项
     *
     * @param item    条件项
     * @param context 评估上下文
     * @return 条件是否满足
     */
    public boolean evaluateItem(WorkflowConditionItemPO item, ConditionContext context) {
        if (item == null || !Boolean.TRUE.equals(item.getEnabled())) {
            return true;
        }

        log.debug("评估条件项: itemId={}, leftType={}, operator={}",
                item.getId(), item.getLeftValueType(), item.getOperatorCode());

        try {
            // 获取左值
            Object leftValue = getLeftValue(item, context);

            // 获取操作符
            OperatorEnum operator = OperatorEnum.fromCode(item.getOperatorCode());

            // 获取右值
            Object rightValue = getRightValue(item);

            // 执行比较
            boolean result = compare(leftValue, rightValue, operator);

            log.debug("条件项评估结果: {} {} {} = {}", leftValue, operator.getSymbol(), rightValue, result);
            return result;
        } catch (Exception e) {
            log.error("条件项评估异常: itemId={}", item.getId(), e);
            return false;
        }
    }

    /**
     * 获取左值
     */
    private Object getLeftValue(WorkflowConditionItemPO item, ConditionContext context) {
        LeftValueTypeEnum leftType = LeftValueTypeEnum.fromCode(item.getLeftValueType());

        if (leftType == LeftValueTypeEnum.CONSTANT) {
            return getConstantFieldValue(item.getLeftConstantCode(), context);
        } else if (leftType == LeftValueTypeEnum.PARAMETER) {
            return getParameterValue(item.getLeftParameterCode(), context);
        }

        return null;
    }

    /**
     * 获取固定参数字段值（工作流固定参数）
     */
    private Object getConstantFieldValue(String constantCode, ConditionContext context) {
        // 优先使用新的 WorkflowFixedParamEnum
        WorkflowFixedParamEnum fixedParam = WorkflowFixedParamEnum.fromCode(constantCode);
        if (fixedParam != null) {
            return getFixedParamValue(fixedParam, context);
        }

        return null;
    }

    /**
     * 获取固定参数值
     */
    private Object getFixedParamValue(WorkflowFixedParamEnum param, ConditionContext context) {
        switch (param) {
            case SUBMITTER_CODE:
                return context.getSubmitterCode();
            case SUBMITTER_DEPT_CODE:
                return context.getSubmitterDeptCode();
            case BIZ_ORGANIZATION_CODE:
                return context.getBizOrganizationCode();
            case BUSINESS_TYPE_CODE:
                return context.getBusinessType();
            default:
                // 尝试从业务快照中获取
                return getFromBusinessSnapshot(param.getCode(), context);
        }
    }

    /**
     * 获取业务参数值（从业务快照中获取）
     */
    private Object getParameterValue(String paramCode, ConditionContext context) {
        if (StrUtil.isEmpty(paramCode)) {
            return null;
        }

        // 检查缓存
        if (context.getParameterCache().containsKey(paramCode)) {
            return context.getParameterCache().get(paramCode);
        }
/*
        // 查询参数定义，确认参数已启用
        WorkflowParameterDefinitionPO paramDef = parameterDefinitionService.getByParamCode(paramCode);
        if (paramDef == null || !Boolean.TRUE.equals(paramDef.getEnabled())) {
            log.warn("参数定义不存在或已禁用: paramCode={}", paramCode);
            return null;
        }*/

        // 从业务快照中获取参数值
        Object value = getFromBusinessSnapshot(paramCode, context);

        // 缓存结果
        context.getParameterCache().put(paramCode, value);

        log.debug("获取业务参数值: paramCode={}, value={}", paramCode, value);
        return value;
    }

    /**
     * 从业务快照中获取值
     * 通过匹配 BusinessWorkflowParamBase 实现类的 code，调用 getValue 获取值
     *
     * @param key     参数编码
     * @param context 条件评估上下文
     * @return 参数值
     */
    private Object getFromBusinessSnapshot(String key, ConditionContext context) {
        if (StrUtil.isEmpty(key)) {
            return null;
        }

        String businessSnapshot = context.getBusinessSnapshot();
        if (StrUtil.isEmpty(businessSnapshot)) {
            log.debug("业务快照为空，无法获取参数值: key={}", key);
            return null;
        }

        // 获取所有 BusinessWorkflowParamBase 的实现类
        try {
            Map<String, BusinessWorkflowParamBase> paramBeans = SpringUtil.getBeansOfType(BusinessWorkflowParamBase.class);

            for (BusinessWorkflowParamBase param : paramBeans.values()) {
                if (key.equals(param.getCode())) {
                    ParamBaseDTO paramBase = ParamBaseDTO.builder()
                            .businessSnapshot(businessSnapshot)
                            .businessType(context.getBusinessType())
                            .businessCode(context.getBusinessCode())
                            .workflowInstanceCode(context.getWorkflowInstanceCode())
                            .bizOrganizationCode(context.getBizOrganizationCode())
                            .submitterCode(context.getSubmitterCode())
                            .build();
                    String value = param.getValue(paramBase);
                    log.debug("匹配到业务参数: code={}, name={}, value={}",
                            param.getCode(), param.getName(), value);
                    return value;
                }
            }

            log.warn("未找到匹配的业务参数实现: key={}", key);
        } catch (Exception e) {
            log.error("获取业务参数值异常: key={}", key, e);
        }

        return null;
    }

    /**
     * 获取右值
     */
    private Object getRightValue(WorkflowConditionItemPO item) {
        RightValueTypeEnum valueType = RightValueTypeEnum.fromCode(item.getRightValueType());
        String literalValue = item.getRightLiteralValue();

        if (StrUtil.isEmpty(literalValue)) {
            return null;
        }

        switch (valueType) {
            case NUMBER:
                try {
                    return new BigDecimal(literalValue);
                } catch (Exception e) {
                    return null;
                }
            case ARRAY:
                try {
                    return JSONUtil.toList(literalValue, String.class);
                } catch (Exception e) {
                    return Arrays.asList(literalValue.split(","));
                }
            case STRING:
            default:
                return literalValue;
        }
    }

    /**
     * 执行比较
     */
    private boolean compare(Object leftValue, Object rightValue, OperatorEnum operator) {
        // 空值判断操作符
        if (operator == OperatorEnum.IS_NULL) {
            return leftValue == null || "".equals(leftValue);
        }
        if (operator == OperatorEnum.IS_NOT_NULL) {
            return leftValue != null && !"".equals(leftValue);
        }

        // 空值情况
        if (leftValue == null) {
            return false;
        }

        // 根据操作符进行比较
        switch (operator) {
            case EQ:
                return isEqual(leftValue, rightValue);
            case NE:
                return !isEqual(leftValue, rightValue);
            case GT:
                return compareValues(leftValue, rightValue) > 0;
            case GE:
                return compareValues(leftValue, rightValue) >= 0;
            case LT:
                return compareValues(leftValue, rightValue) < 0;
            case LE:
                return compareValues(leftValue, rightValue) <= 0;
            case IN:
                return isIn(leftValue, rightValue);
            case NOT_IN:
                return !isIn(leftValue, rightValue);
            case LIKE:
                return contains(leftValue, rightValue);
            case NOT_LIKE:
                return !contains(leftValue, rightValue);
            case STARTS_WITH:
                return startsWith(leftValue, rightValue);
            case ENDS_WITH:
                return endsWith(leftValue, rightValue);
            case BETWEEN:
                return isBetween(leftValue, rightValue);
            default:
                return false;
        }
    }

    /**
     * 判断相等
     */
    private boolean isEqual(Object left, Object right) {
        if (left == null || right == null) {
            return left == right;
        }
        if (left instanceof Number && right instanceof Number) {
            return new BigDecimal(left.toString()).compareTo(new BigDecimal(right.toString())) == 0;
        }
        if (left instanceof Date && right instanceof String) {
            try {
                Date rightDate = parseDate((String) right);
                return left.equals(rightDate);
            } catch (Exception e) {
                return false;
            }
        }
        return String.valueOf(left).equals(String.valueOf(right));
    }

    /**
     * 比较大小
     */
    private int compareValues(Object left, Object right) {
        if (left == null || right == null) {
            return left == null ? (right == null ? 0 : -1) : 1;
        }

        // 数字比较
        if (left instanceof Number && right instanceof Number) {
            return new BigDecimal(left.toString()).compareTo(new BigDecimal(right.toString()));
        }

        // 日期比较
        if (left instanceof Date && right instanceof Date) {
            return ((Date) left).compareTo((Date) right);
        }
        if (left instanceof Date && right instanceof String) {
            try {
                Date rightDate = parseDate((String) right);
                return ((Date) left).compareTo(rightDate);
            } catch (Exception e) {
                return 0;
            }
        }

        // 字符串比较
        return String.valueOf(left).compareTo(String.valueOf(right));
    }

    /**
     * 判断是否包含于列表
     */
    private boolean isIn(Object left, Object right) {
        if (left == null || right == null) {
            return false;
        }

        Collection<?> rightList;
        if (right instanceof Collection) {
            rightList = (Collection<?>) right;
        } else if (right instanceof String) {
            String rightStr = (String) right;
            if (rightStr.startsWith("[")) {
                rightList = JSONUtil.toList(rightStr, String.class);
            } else {
                rightList = Arrays.asList(rightStr.split(","));
            }
        } else {
            return false;
        }

        String leftStr = String.valueOf(left);
        return rightList.stream().anyMatch(item -> String.valueOf(item).equals(leftStr));
    }

    /**
     * 判断是否包含
     */
    private boolean contains(Object left, Object right) {
        if (left == null || right == null) {
            return false;
        }
        return String.valueOf(left).contains(String.valueOf(right));
    }

    /**
     * 判断是否开头是
     */
    private boolean startsWith(Object left, Object right) {
        if (left == null || right == null) {
            return false;
        }
        return String.valueOf(left).startsWith(String.valueOf(right));
    }

    /**
     * 判断是否结尾是
     */
    private boolean endsWith(Object left, Object right) {
        if (left == null || right == null) {
            return false;
        }
        return String.valueOf(left).endsWith(String.valueOf(right));
    }

    /**
     * 判断是否在区间内
     */
    private boolean isBetween(Object left, Object right) {
        if (left == null || right == null) {
            return false;
        }

        List<?> rangeList;
        if (right instanceof List) {
            rangeList = (List<?>) right;
        } else if (right instanceof String) {
            try {
                rangeList = JSONUtil.toList((String) right, Object.class);
            } catch (Exception e) {
                return false;
            }
        } else {
            return false;
        }

        if (rangeList.size() < 2) {
            return false;
        }

        Object min = rangeList.get(0);
        Object max = rangeList.get(1);

        return compareValues(left, min) >= 0 && compareValues(left, max) <= 0;
    }

    /**
     * 组合结果
     */
    private boolean combineResults(List<Boolean> results, ConditionLogicTypeEnum logicType) {
        if (CollUtil.isEmpty(results)) {
            return true;
        }

        switch (logicType) {
            case AND:
                return results.stream().allMatch(b -> b);
            case OR:
                return results.stream().anyMatch(b -> b);
            case NOT:
                return !results.stream().allMatch(b -> b);
            default:
                return true;
        }
    }

    /**
     * 解析日期字符串
     */
    private Date parseDate(String dateStr) throws ParseException {
        String[] patterns = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd"};
        for (String pattern : patterns) {
            try {
                return new SimpleDateFormat(pattern).parse(dateStr);
            } catch (ParseException ignored) {
            }
        }
        throw new ParseException("无法解析日期: " + dateStr, 0);
    }
}
