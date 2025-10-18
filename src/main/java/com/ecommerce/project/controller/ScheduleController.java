package com.ecommerce.project.controller;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;

import com.ecommerce.project.mappers.ScheduleMapper;
import com.ecommerce.project.service.ScheduleService;

@Controller
@EnableScheduling
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;
    
    @Autowired
    private ScheduleMapper scheduleMapper;

    // 30분 마다 실행
    @Scheduled(cron = "0 0/30 * * * *")
    public void finishBidTime() {
        Date now = new Date();
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String formatNow =  fmt.format(now);

        System.out.println(formatNow);

        scheduleMapper.insertSucBidInfo(formatNow);
    }
}
