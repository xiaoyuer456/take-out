package com.sky.task;


import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class OrderTask {
    private final OrderMapper orderMapper;

    public OrderTask(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    /**
     * 处理超时订单任务
     */
    //@Scheduled(cron = "0 * * * * ?") // 每分钟执行一次
    @Scheduled(cron = "1/5 * * * * ?")  // 5秒执行一次
    public void processTimeoutOrder() {
        log.info("处理超时订单任务", LocalDateTime.now()) ;
        //查询超时订单
        LocalDateTime time = LocalDateTime.now().plusMinutes(-15);
        List<Orders> ordersList =  orderMapper.getByStatusAndOrderTimeLT(Orders.PENDING_PAYMENT, time) ;

        if (ordersList != null && !ordersList.isEmpty()) {
            //处理超时订单
            for (Orders orders : ordersList) {
                orders.setStatus(Orders.CANCELLED);
                orders.setCancelReason("订单超时，取消订单");
                orders.setCancelTime(LocalDateTime.now());
                orderMapper.update(orders);
            }
        }
    }


    // @Scheduled(cron = "0 0 1 * * ?")  //0 0 1 * * ? 每天凌晨1点执行一次
    @Scheduled(cron = "1/5 * * * * ?") // 5秒执行一次
    public void processDeliveryOrder() {
        log.info("处理派送订单任务", LocalDateTime.now()) ;

        LocalDateTime time = LocalDateTime.now().plusMinutes(-60);
        List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS, time);

        if (ordersList != null && !ordersList.isEmpty()) {

            for (Orders orders : ordersList) {
                orders.setStatus(Orders.CANCELLED);
                orders.setCancelReason("订单超时，取消订单");
                orders.setCancelTime(LocalDateTime.now());
                orderMapper.update(orders);
            }
        }

    }


 }



