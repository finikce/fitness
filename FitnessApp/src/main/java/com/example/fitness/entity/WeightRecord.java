package com.example.fitness.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 体重及营养目标记录 —— 对应表 weight_records
 */
public class WeightRecord {
    private Integer weightId;
    private Integer userId;
    private LocalDate recordDate;
    private Double weight;
    private Double targetFiber;     // 建议膳食纤维
    private Double targetProtein;   // 建议蛋白质
    private Double targetCarbs;     // 建议碳水
    private Double targetFat;       // 建议脂肪
    private LocalDateTime createTime;

    public WeightRecord() {}

    public WeightRecord(Integer userId, LocalDate recordDate, Double weight) {
        this.userId = userId;
        this.recordDate = recordDate;
        this.weight = weight;
    }

    public Integer getWeightId() { return weightId; }
    public void setWeightId(Integer weightId) { this.weightId = weightId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    public Double getTargetFiber() { return targetFiber; }
    public void setTargetFiber(Double targetFiber) { this.targetFiber = targetFiber; }
    public Double getTargetProtein() { return targetProtein; }
    public void setTargetProtein(Double targetProtein) { this.targetProtein = targetProtein; }
    public Double getTargetCarbs() { return targetCarbs; }
    public void setTargetCarbs(Double targetCarbs) { this.targetCarbs = targetCarbs; }
    public Double getTargetFat() { return targetFat; }
    public void setTargetFat(Double targetFat) { this.targetFat = targetFat; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "WeightRecord{weightId=" + weightId + ", recordDate=" + recordDate +
                ", weight=" + weight + ", targetProtein=" + targetProtein +
                ", targetCarbs=" + targetCarbs + ", targetFat=" + targetFat +
                ", targetFiber=" + targetFiber + '}';
    }
}
