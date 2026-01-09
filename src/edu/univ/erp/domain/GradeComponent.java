package edu.univ.erp.domain;

public class GradeComponent {
    private String componentId;
    private String sectionId;
    private String name;
    private double weight; 
    private Double fullMarks;

    public GradeComponent(String componentId, String sectionId, String name, double weight, Double fullMarks) {
        this.componentId = componentId;
        this.sectionId = sectionId;
        this.name = name;
        this.weight = weight;
        this.fullMarks = fullMarks;
    }
    public String getComponentId() {
        return componentId;
    }
    public String getSectionId() {
        return sectionId;
    }
    public String getName() {
        return name;
    }
    public double getWeight() {
        return weight;
    }
    public Double getFullMarks() {
        return fullMarks;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setWeight(double weight) {
        this.weight = weight;
    }
    public void setFullMarks(Double fullMarks) {
        this.fullMarks = fullMarks;
    }
}
