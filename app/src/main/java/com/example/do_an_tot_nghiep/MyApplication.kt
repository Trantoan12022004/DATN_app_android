package com.example.do_an_tot_nghiep

import android.app.Application
import com.cloudinary.android.MediaManager // Dán dòng này vào

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val config = mapOf(
            "cloud_name" to "dk0tavmu2",
            "secure" to true
        )

        // Nếu dòng này vẫn đỏ sau khi dán import, chắc chắn là do bước 2 bị lỗi
        MediaManager.init(this, config)
    }
}