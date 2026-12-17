package com.neusoft.metricspro.service;

import java.util.List;
import java.util.Map;

public interface IWorkbenchService {

    Map getOverview();

    List getResidentRows();

    List getTodos();

    List getAlerts();

    Map handleAlert(Integer alertId, Map body);
}
