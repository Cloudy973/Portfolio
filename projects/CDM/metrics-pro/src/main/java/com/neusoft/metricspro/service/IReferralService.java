package com.neusoft.metricspro.service;

import java.util.List;
import java.util.Map;

public interface IReferralService {

    List getReferralList();

    Map getReferralDetail(Integer id);

    Map getStats();

    List getConsultationList();

    Map getConsultationDetail(Integer id);
}
