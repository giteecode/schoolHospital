package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.vo.NotificationVO;

import java.util.List;

/**
 * 通知服务接口
 */
public interface NotificationService {

    /**
     * 获取用户通知列表
     *
     * @param userId 用户ID
     * @param pageSize 每页数量
     * @return 通知列表
     */
    List<NotificationVO> getUserNotifications(Long userId, Integer pageSize);

    /**
     * 获取用户通知列表（分页）
     *
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页通知列表
     */
    Page<NotificationVO> getUserNotificationsPage(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取未读数量
     *
     * @param userId 用户ID
     * @return 未读数量
     */
    Integer getUnreadCount(Long userId);

    /**
     * 标记为已读
     *
     * @param notificationId 通知ID
     */
    void markAsRead(Long notificationId);

    /**
     * 创建通知
     *
     * @param userId 用户ID
     * @param title 通知标题
     * @param content 通知内容
     * @param type 通知类型（1-预约成功，2-预约取消，3-就诊提醒，4-系统公告）
     */
    void createNotification(Long userId, String title, String content, Integer type);

    /**
     * 一键已读
     *
     * @param userId 用户ID
     */
    void markAllAsRead(Long userId);
}
