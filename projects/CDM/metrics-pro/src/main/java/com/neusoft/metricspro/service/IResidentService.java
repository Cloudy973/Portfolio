package com.neusoft.metricspro.service;

import java.util.List;
import java.util.Map;

public interface IResidentService {

    Map getProfile(Integer residentId);

    Map updateProfile(Integer residentId, Map body);

    List getDiseases(Integer residentId);

    List getMedications(Integer residentId);

    Map getLifestyle(Integer residentId);

    List getReports(Integer residentId);

    List getFollowups(Integer residentId);

    List getChanges(Integer residentId);
}
