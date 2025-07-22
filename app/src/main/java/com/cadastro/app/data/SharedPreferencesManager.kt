//package com.cadastro.app.data
//
//import android.content.Context
//
//class SharedPreferencesManage(context: Context) {
//    private val sharedPreferences = context.getSharedPreferences("registrations_db", Context.MODE_PRIVATE)
//
//    fun saveRegistrations(registrations: List<RegistrationData>) {
//        sharedPreferences.edit().putString("num_registrations", registrations.size.toString()).apply()
//    }
//
//    fun getRegistrations(): List<RegistrationData> {
//        val numRegs = sharedPreferences.getString("num_registrations", "0")?.toIntOrNull() ?: 0
//        if (numRegs > 0) {
//            return emptyList()
//        }
//        return emptyList()
//    }
//}