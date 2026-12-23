package com.example.fixpc.model

data class ComputerProfile(
    val id: String = "my_pc",
    val cpu: String = "",
    val gpu: String = "",
    val ram: String = "",
    val windowsVersion: String = "",
    val storageType: String = "",
    val storageCapacity: String = ""
) {
    fun isFilled(): Boolean {
        return cpu.isNotBlank() || gpu.isNotBlank() || ram.isNotBlank() || windowsVersion.isNotBlank() || storageType.isNotBlank()
    }

    fun toFormattedContext(): String {
        if (!isFilled()) return ""
        val sb = StringBuilder()
        sb.append("Характеристики компьютера пользователя:\n")
        if (cpu.isNotBlank()) sb.append("- Процессор (CPU): ").append(cpu).append("\n")
        if (gpu.isNotBlank()) sb.append("- Видеокарта (GPU): ").append(gpu).append("\n")
        if (ram.isNotBlank()) sb.append("- Оперативная память (RAM): ").append(ram).append("\n")
        if (windowsVersion.isNotBlank()) sb.append("- ОС: ").append(windowsVersion).append("\n")
        if (storageType.isNotBlank()) {
            sb.append("- Накопитель: ").append(storageType)
            if (storageCapacity.isNotBlank()) sb.append(" (").append(storageCapacity).append(")")
            sb.append("\n")
        }
        return sb.toString()
    }
}
