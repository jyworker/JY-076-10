package com.iyzipay.disposalcenter.model;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.ArrayList;
import java.util.List;

public class FixSuggestion {

    private String suggestionId;
    private String rootCauseCode;
    private String title;
    private String description;
    private List<String> steps;
    private String severity;
    private boolean autoFixable;
    private String autoFixCommand;
    private int estimatedResolutionMinutes;

    public FixSuggestion() {
        this.steps = new ArrayList<String>();
    }

    public String getSuggestionId() {
        return suggestionId;
    }

    public void setSuggestionId(String suggestionId) {
        this.suggestionId = suggestionId;
    }

    public String getRootCauseCode() {
        return rootCauseCode;
    }

    public void setRootCauseCode(String rootCauseCode) {
        this.rootCauseCode = rootCauseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getSteps() {
        return steps;
    }

    public void setSteps(List<String> steps) {
        this.steps = steps;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public boolean isAutoFixable() {
        return autoFixable;
    }

    public void setAutoFixable(boolean autoFixable) {
        this.autoFixable = autoFixable;
    }

    public String getAutoFixCommand() {
        return autoFixCommand;
    }

    public void setAutoFixCommand(String autoFixCommand) {
        this.autoFixCommand = autoFixCommand;
    }

    public int getEstimatedResolutionMinutes() {
        return estimatedResolutionMinutes;
    }

    public void setEstimatedResolutionMinutes(int estimatedResolutionMinutes) {
        this.estimatedResolutionMinutes = estimatedResolutionMinutes;
    }

    public void addStep(String step) {
        this.steps.add(step);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
    }
}
