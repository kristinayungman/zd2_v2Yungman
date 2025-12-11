package com.example.zd2_v2

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View

class MainScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_screen)
    }

    fun discussion(view: View) {
        val intent = Intent(this@MainScreen, ChatListScreen::class.java)
        startActivity(intent)
    }

    fun favorites(view: View) {
        val intent = Intent(this@MainScreen, MoviesScreen::class.java)
        startActivity(intent)
    }
}