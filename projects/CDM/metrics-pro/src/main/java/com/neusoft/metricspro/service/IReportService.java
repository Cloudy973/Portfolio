package com.neusoft.metricspro.service;

import java.util.List;
import java.util.Map;

public interface IReportService {

    List getPending();

    List getItems(Integer reportId);

    Map archiveReport(Integer reportId, Map body);

    List updateItems(Integer reportId, Map body);
}
