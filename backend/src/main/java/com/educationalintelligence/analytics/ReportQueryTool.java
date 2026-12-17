package com.educationalintelligence.analytics;

import com.educationalintelligence.harness.AgentTool;
import java.util.Objects;

public final class ReportQueryTool implements AgentTool<ReportQuery, ReportData> {
    private final SyntheticAnalytics analytics;

    public ReportQueryTool(SyntheticAnalytics analytics) { this.analytics = Objects.requireNonNull(analytics); }
    public String id() { return "query-education"; }
    public Class<ReportQuery> inputType() { return ReportQuery.class; }
    public Class<ReportData> outputType() { return ReportData.class; }
    public ReportData execute(ReportQuery input) { return analytics.query(input); }
}
