package com.example.innovex

import android.app.Application
import com.example.innovex.data.AuthRepository
import com.example.innovex.data.MeetingRepository
import com.example.innovex.data.ProjectRepository

class InnovexApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AuthRepository.init(this)
        ProjectRepository.init(this)
        MeetingRepository.init(this)
    }
}
