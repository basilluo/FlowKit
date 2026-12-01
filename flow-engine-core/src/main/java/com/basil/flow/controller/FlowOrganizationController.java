package com.basil.flow.controller;

import cn.hutool.extra.spring.SpringUtil;
import com.basil.flow.common.base.model.BaseResult;
import com.basil.flow.common.base.web.BaseController;
import com.basil.flow.api.organization.OrganizationDTO;
import com.basil.flow.api.organization.OrganizationQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

/**
 * 组织机构查询 — 供前端选择分配机构使用
 *
 * @author FlowEngine
 */
@Slf4j
@RestController
@RequestMapping("/flow/inner/organization")
public class FlowOrganizationController extends BaseController {

    /**
     * 获取所有可选的组织机构列表
     */
    @GetMapping("/list")
    public BaseResult<List<OrganizationDTO>> list() {
        try {
            OrganizationQueryService organizationQueryService = SpringUtil.getBean(OrganizationQueryService.class);
            List<OrganizationDTO> list = organizationQueryService.listAllOrganizations();
            return success(list != null ? list : Collections.emptyList());
        } catch (Exception e) {
            log.error("查询组织机构列表失败", e);
            return success(Collections.emptyList());
        }
    }
}
