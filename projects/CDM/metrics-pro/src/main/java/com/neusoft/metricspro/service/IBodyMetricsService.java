package com.neusoft.metricspro.service;

import java.util.Date;
import java.util.Map;

public interface IBodyMetricsService {

    Map getBodyMetrics(String userID, Integer days);

    Map getByResident(String residentId, Integer days);

    Map getTrend(String residentId, String indicator);

    Map getBpAssessment(String residentId, Date asOf);
}