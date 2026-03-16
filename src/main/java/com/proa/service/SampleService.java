package com.proa.service;

import com.proa.mapper.SampleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SampleService {

    //private final SampleMapper sampleMapper;

    @Autowired
    SampleMapper sampleMapper;

    public Map<String, Object> selectSample(Map<String, Object> param) {
        return sampleMapper.selectSample(param);
    }
    public List<Map<String, Object>> serviceList(Map<String, Object> param) {
        return sampleMapper.serviceList(param);
    }
    public List<Map<String, Object>> actionList(Map<String, Object> param) {
        return sampleMapper.actionList(param);
    }

    public List<Map<String, Object>> eventList(Map<String, Object> param) {
        return sampleMapper.eventList(param);
    }

    public Map<String, Object> getSvcLimitCnt(Map<String, Object> param) {
        return sampleMapper.getSvcLimitCnt(param);
    }

    public void updateEventStatus(Map<String, Object> param) {
        sampleMapper.updateEventStatus(param);
    }

    public void updateActionDetail(Map<String, Object> param) {
        sampleMapper.updateActionDetail(param);
    }


}
