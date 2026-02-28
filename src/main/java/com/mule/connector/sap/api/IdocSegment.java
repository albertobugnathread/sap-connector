package com.mule.connector.sap.api;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a single segment within an IDoc document.
 * Each segment contains a set of fields (key-value pairs) and may have child segments.
 */
public class IdocSegment implements Serializable {

    private static final long serialVersionUID = 1L;

    private String segmentName;
    private String segmentType;
    private Map<String, String> fields;
    private List<IdocSegment> children;

    public IdocSegment() {
        this.fields = new LinkedHashMap<>();
        this.children = new ArrayList<>();
    }

    public IdocSegment(String segmentName, String segmentType) {
        this();
        this.segmentName = segmentName;
        this.segmentType = segmentType;
    }

    public String getSegmentName() { return segmentName; }
    public void setSegmentName(String segmentName) { this.segmentName = segmentName; }

    public String getSegmentType() { return segmentType; }
    public void setSegmentType(String segmentType) { this.segmentType = segmentType; }

    public Map<String, String> getFields() { return fields; }
    public void setFields(Map<String, String> fields) { this.fields = fields; }

    public void addField(String name, String value) { this.fields.put(name, value); }

    public List<IdocSegment> getChildren() { return children; }
    public void setChildren(List<IdocSegment> children) { this.children = children; }

    public void addChild(IdocSegment child) { this.children.add(child); }

    @Override
    public String toString() {
        return "IdocSegment{" +
                "type='" + segmentType + '\'' +
                ", fields=" + fields.size() +
                ", children=" + children.size() +
                '}';
    }
}
