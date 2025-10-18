package com.ecommerce.project.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.project.mappers.ScheduleMapper;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleMapper scheduleMapper;


}
