package com.example.fitness.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 饮食记录 —— 对应表 diet_records
 */
public class DietRecord {
    private Integer dietId;
    private Integer userId;
    private LocalDate mealDate;     // 注意字段名是 meal_date
    private String mealType;
    private String foodName;
    private Integer calories;       // 库里是 INT，所以用 Integer
    private String remark;
    private LocalDateTime createTime;

    public DietRecord() {}

    public DietRecord(Integer userId, LocalDate mealDate, String mealType,
                      String foodName, Integer calories) {
        this.userId = userId;
        this.mealDate = mealDate;
        this.mealType = mealType;
        this.foodName = foodName;
        this.calories = calories;
    }

    public Integer getDietId() { return dietId; }
    public void setDietId(Integer dietId) { this.dietId = dietId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public LocalDate getMealDate() { return mealDate; }
    public void setMealDate(LocalDate mealDate) { this.mealDate = mealDate; }
    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }
    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }
    public Integer getCalories() { return calories; }
    public void setCalories(Integer calories) { this.calories = calories; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "DietRecord{dietId=" + dietId + ", mealDate=" + mealDate +
                ", mealType='" + mealType + "', foodName='" + foodName +
                "', calories=" + calories + ", remark='" + remark + "'}";
    }
}