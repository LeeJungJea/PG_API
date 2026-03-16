package com.proa.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface SampleMapper {
    Map<String, Object> selectSample(Map<String, Object> param);
    List<Map<String, Object>> serviceList(Map<String, Object> param);
    List<Map<String, Object>> actionList(Map<String, Object> param);
    List<Map<String, Object>> eventList(Map<String, Object> param);
    Map<String, Object> getSvcLimitCnt(Map<String, Object> param);
    void updateEventStatus(Map<String, Object> param);
    void updateActionDetail(Map<String, Object> param);

}
