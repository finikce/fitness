package com.example.fitness.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 训练动作记录 —— 对应表 training_records
 */
public class TrainingRecord {
    private Integer trainingId;
    private Integer userId;
    private LocalDate trainDate;        // 字段名 train_date
    private String actionName;          // 动作名称
    private Integer reps;               // 个数
    private Integer sets;               // 组数
    private String photoPath;           // 照片本地路径
    private LocalDateTime createTime;

    public TrainingRecord() {}

    public TrainingRecord(Integer userId, LocalDate trainDate, String actionName,
                          Integer reps, Integer sets) {
        this.userId = userId;
        this.trainDate = trainDate;
        this.actionName = actionName;
        this.reps = reps;
        this.sets = sets;
    }

    public Integer getTrainingId() { return trainingId; }
    public void setTrainingId(Integer trainingId) { this.trainingId = trainingId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public LocalDate getTrainDate() { return trainDate; }
    public void setTrainDate(LocalDate trainDate) { this.trainDate = trainDate; }
    public String getActionName() { return actionName; }
    public void setActionName(String actionName) { this.actionName = actionName; }
    public Integer getReps() { return reps; }
    public void setReps(Integer reps) { this.reps = reps; }
    public Integer getSets() { return sets; }
    public void setSets(Integer sets) { this.sets = sets; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "TrainingRecord{trainingId=" + trainingId + ", trainDate=" + trainDate +
                ", actionName='" + actionName + "', reps=" + reps + ", sets=" + sets + '}';
    }
}