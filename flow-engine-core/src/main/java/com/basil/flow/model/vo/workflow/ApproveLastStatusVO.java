package com.basil.flow.model.vo.workflow;

import lombok.Data;

import java.util.List;

/**
 * @Author luole
 * description:
 */
@Data
public class ApproveLastStatusVO {


    /**
     * "waitDealItemInfo":代办详情，"completedItemInfo":已办详情，
     * "ccToMeItemsInfo":抄送详情，"submitItemsInfo":提交详情，"noState":无状态
     */
    private String pageType;


    /**
     * 页面参数
     */
    private ApproveLastStatusParamVO param;
    /**
     * 页面按钮
     * */
    /**
     * 按钮 annotation:发起批注，modifyData:编辑数据，transfer:转交，carbonCopy:抄送,提交人抄送通知按钮：submitterCarbonCopy，reject:拒绝，agree:同意,deal:处理
     */
    private List<String> buttonList;
}
