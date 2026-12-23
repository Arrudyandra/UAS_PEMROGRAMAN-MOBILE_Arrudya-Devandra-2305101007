package com.example.model

enum class StockCategory(val label: String) {
  MAKAN("Makan"),
  MANDI("Mandi"),
  KEBERSIHAN("Kebersihan"),
  LAINNYA("Lainnya");

  companion object {
    fun fromName(name: String): StockCategory =
      entries.firstOrNull { it.name == name } ?: LAINNYA
  }
}

enum class StockStatus(val label: String, val sortOrder: Int) {
  HABIS("Habis", 0),
  MENIPIS("Menipis", 1),
  AMAN("Aman", 2);

  fun nextStatus(): StockStatus =
    when (this) {
      AMAN -> MENIPIS
      MENIPIS -> HABIS
      HABIS -> AMAN
    }

  companion object {
    fun fromName(name: String): StockStatus =
      entries.firstOrNull { it.name == name } ?: AMAN
  }
}

enum class StockFilterStatus(val label: String) {
  SEMUA("Semua"),
  PERLU_DIBELI("Perlu Dibeli"),
  HABIS("Habis"),
  MENIPIS("Menipis"),
  AMAN("Aman"),
}

enum class RoutineRepeatType(val label: String) {
  HARIAN("Harian"),
  SEKALI("Sekali saja");

  companion object {
    fun fromName(name: String): RoutineRepeatType =
      entries.firstOrNull { it.name == name } ?: HARIAN
  }
}

enum class ExpenseCategory(val label: String) {
  MAKAN("Makan"),
  TRANSPORTASI("Transportasi"),
  KEBUTUHAN_KOST("Kebutuhan Kost"),
  HIBURAN("Hiburan"),
  LAINNYA("Lainnya");

  companion object {
    fun fromName(name: String): ExpenseCategory =
      entries.firstOrNull { it.name == name } ?: LAINNYA
  }
}
