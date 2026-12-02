package com.hsabsaber.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val date: String,          // yyyy-MM-dd
    val buy: Double,
    val units: Double,
    val unit: Double,          // سعر شراء الوحدة
    val mType: String,         // "pct" | "amt"
    val mVal: Double,
    val sell: Double,
    val pUnit: Double,
    val profit: Double,
    val sales: Double,
    val margin: Double,
    val roi: Double,
    val updatedAt: Long = 0,
    val deleted: Boolean = false,
    val dirty: Boolean = true  // يحتاج مزامنة
)

@Entity(tableName = "compare_options")
data class CompareEntity(
    @PrimaryKey val id: String,
    val name: String,
    val buy: Double,
    val units: Double,
    val unit: Double,
    val mType: String,
    val mVal: Double,
    val sell: Double,
    val pUnit: Double,
    val profit: Double,
    val sales: Double,
    val margin: Double,
    val roi: Double,
    val updatedAt: Long = 0,
    val deleted: Boolean = false,
    val dirty: Boolean = true
)
