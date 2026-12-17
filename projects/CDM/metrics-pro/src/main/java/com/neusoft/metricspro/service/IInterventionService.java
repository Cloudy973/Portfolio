package com.neusoft.metricspro.service;

import java.util.List;
import java.util.Map;

public interface IInterventionService {

    Map getPlan(Integer residentId);

    List getFollowups(Integer residentId);

    List getTasks(Integer residentId);

    Map getAdherence(Integer residentId);

    Map updatePlan(Integer residentId, Map body);

    Map createFollowup(Map body);
}
